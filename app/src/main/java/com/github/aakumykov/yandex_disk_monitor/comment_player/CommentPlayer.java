package com.github.aakumykov.yandex_disk_monitor.comment_player;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;

import com.github.aakumykov.sound_player_api.PlayerState;
import com.github.aakumykov.sound_player_api.SoundItem;
import com.github.aakumykov.sound_player_api.SoundPlayer;
import com.github.aakumykov.sound_player_api.SoundPlayerCallback;
import com.github.aakumykov.yandex_disk_monitor.SoundStateChanger;
import com.github.aakumykov.yandex_disk_monitor.enums.SoundFileState;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.other.SoundFile;
import com.github.aakumykov.yandex_disk_monitor.sound_data_source.SoundLocalDataSource2;
import com.github.aakumykov.yandex_disk_monitor.utils.EnumUtils;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;

import java.io.File;
import java.io.IOException;
import java.util.List;

import javax.inject.Inject;

public class CommentPlayer implements SoundPlayer {

    private static final String TAG = CommentPlayer.class.getSimpleName();

    private final SoundLocalDataSource2 mSoundLocalDataSource;
    private final SoundStateChanger mSoundStateChanger;
    private final Observer<? super PlayerState> mPlayerStateObserver;
    private final SoundPlayer mSoundPlayer;

    @Nullable private CloudItem mCurrentItem;


    @Inject
    public CommentPlayer(SoundPlayer soundPlayer,
                         SoundLocalDataSource2 soundLocalDataSource,
                         SoundStateChanger soundStateChanger
    ) {
        mSoundPlayer = soundPlayer;
        mSoundLocalDataSource = soundLocalDataSource;
        mSoundStateChanger = soundStateChanger;

        /* Слушателя нужно создавать именно так. Если указать this::onPlayerStateChanged в месте подписки,
        создастся анонимный класс, который не получится потом отписать. */
        mPlayerStateObserver = new Observer<PlayerState>() {
            @Override
            public void onChanged(PlayerState playerState) {
                onPlayerStateChanged(playerState);
            }
        };

        mSoundPlayer.getPlayerState().observeForever(mPlayerStateObserver);
    }


    public void playOrPause(@Nullable CloudItem itemToPlay) {

        if (null == itemToPlay) {
            setError(new IllegalArgumentException("Argument cannot be null"));
            return;
        }

        if (isPlayingAnotherItem(itemToPlay)) {
            forceStop();
            play(itemToPlay);
            return;
        }

        if (isPlaying())
            pause();
        else if(isPaused())
            resume();
        else
            play(itemToPlay);
    }

    /**
     * Останавливает воспроизведение и помечает текущий CloudItem
     * как SoundFileState.STOPPED, не дожидаясь изменения состояния SoundPlayer
     * (прихода нового PlayerState).
     */
    public void forceStop() {
        stop();
        setStoppedSoundState();
    }


    // SoundPlayer
    @Override
    public void pause() {
        mSoundPlayer.pause();
    }

    @Override
    public void resume() {
        mSoundPlayer.resume();
    }

    @Override
    public void stop() {
        mSoundPlayer.stop();
    }

    @Override
    public boolean isPlaying() {
        return null != mSoundPlayer && mSoundPlayer.isPlaying();
    }

    @Override
    public boolean isPaused() {
        return null != mSoundPlayer && mSoundPlayer.isPaused();
    }

    @Override
    public LiveData<PlayerState> getPlayerState() {
        return mSoundPlayer.getPlayerState();
    }

    @Override
    public void play(@NonNull SoundItem soundItem) {
        mSoundPlayer.play(soundItem);
    }

    @Override
    public void play(List<SoundItem> soundItemList) {
        mSoundPlayer.play(soundItemList);
    }

    @Override
    public void skipToNext() {
        mSoundPlayer.skipToNext();
    }

    @Override
    public void skipToPrev() {
        mSoundPlayer.skipToPrev();
    }

    @Override
    public boolean isStopped() {
        return mSoundPlayer.isStopped();
    }

    @Override
    public void release() {
        mSoundPlayer.getPlayerState().removeObserver(mPlayerStateObserver);
        mSoundPlayer.release();
    }

    @Override
    public void addCallback(SoundPlayerCallback callback) {
        mSoundPlayer.addCallback(callback);
    }

    @Override
    public void removeCallback(SoundPlayerCallback callback) {
        mSoundPlayer.removeCallback(callback);
    }

    @Nullable @Override
    public Throwable getError() {
        return mSoundPlayer.getError();
    }

    @Override
    public void setError(@NonNull Throwable throwable) {
        mSoundPlayer.setError(throwable);
    }

    @Nullable @Override
    public SoundItem getCurrentItem() {
        return mSoundPlayer.getCurrentItem();
    }

    @NonNull @Override
    public PlayerState getCurrentState() {
        return mSoundPlayer.getCurrentState();
    }


    private void play(@NonNull CloudItem cloudItem) {
        try {
            mCurrentItem = cloudItem;
            final File file = mSoundLocalDataSource.getSoundFile(cloudItem.id);
            final SoundFile soundFile = new SoundFile(cloudItem.id, cloudItem.name, file);
            mSoundPlayer.play(soundFile);
        }
        catch (IOException e) {
            mCurrentItem = null;
            Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
        }
    }

    private void onPlayerStateChanged(PlayerState playerState) {

        if (null == mCurrentItem)
            return;

        switch (playerState) {
            case PLAYING:
            case RESUMED:
                mSoundStateChanger.setState(mCurrentItem, SoundFileState.PLAYING);
                break;

            case PAUSED:
                mSoundStateChanger.setState(mCurrentItem, SoundFileState.PAUSED);
                break;

            case STOPPED:
                setStoppedSoundState();
                break;

            case ERROR:
                mSoundStateChanger.setErrorState(mCurrentItem, mSoundPlayer.getError());
                break;


            case WAITING:
            case IDLE:
                // Не преобразую в SoundFileState.
                break;

            default:
                EnumUtils.throwUnknownValue(playerState);
                break;
        }
    }

    private void clearCurrentItem() {
        mCurrentItem = null;
    }

    private boolean isPlayingAnotherItem(@NonNull CloudItem itemToPlay) {
        if (null == mCurrentItem)
            return false;
        return ! mCurrentItem.id.equals(itemToPlay.id);
    }

    private void setStoppedSoundState() {
        if (null != mCurrentItem) {
            mSoundStateChanger.setState(mCurrentItem, SoundFileState.STOPPED);
            clearCurrentItem();
        }
    }
}
