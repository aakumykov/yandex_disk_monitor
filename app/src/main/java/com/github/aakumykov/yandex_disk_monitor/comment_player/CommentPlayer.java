package com.github.aakumykov.yandex_disk_monitor.comment_player;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;

import com.github.aakumykov.sound_player_api.PlayerState;
import com.github.aakumykov.sound_player_api.SoundItem;
import com.github.aakumykov.sound_player_api.SoundPlayer;
import com.github.aakumykov.yandex_disk_monitor.enums.SoundFileState;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.other.SoundFile;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.SoundStateChanger;
import com.github.aakumykov.yandex_disk_monitor.sound_data_source.SoundLocalDataSource2;
import com.github.aakumykov.yandex_disk_monitor.utils.EnumUtils;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;

import java.io.File;
import java.io.IOException;

import javax.inject.Inject;

public class CommentPlayer {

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
            mSoundPlayer.setError(new IllegalArgumentException("Argument cannot be null"));
            return;
        }

        if (isPlayingAnotherItem(itemToPlay)) {
            forceStop();
            play(itemToPlay);
            return;
        }

        if (mSoundPlayer.isPlaying())
            mSoundPlayer.pause();
        else if(mSoundPlayer.isPaused())
            mSoundPlayer.resume();
        else
            play(itemToPlay);
    }

    public void resume() {
        mSoundPlayer.resume();
    }

    public void pause() {
        mSoundPlayer.pause();
    }

    public void stop() {
        mSoundPlayer.stop();
    }

    /**
     * Останавливает воспроизведение и помечает текущий CloudItem
     * как SoundFileState.STOPPED, не дожидаясь изменения состояния SoundPlayer
     * (прихода нового PlayerState).
     */
    public void forceStop() {
        mSoundPlayer.stop();
        applyStoppedSoundState();
    }

    public void skipToNext() {
        mSoundPlayer.skipToNext();
    }

    public void skipToPrev() {
        mSoundPlayer.skipToPrev();
    }

    public LiveData<PlayerState> getPlayerState() {
        return mSoundPlayer.getPlayerState();
    }

    public SoundItem getCurrentItem() {
        return mSoundPlayer.getCurrentItem();
    }

    public Throwable getError() {
        return mSoundPlayer.getError();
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
                applyStoppedSoundState();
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

    private boolean isPlayingAnotherItem(@NonNull CloudItem itemToPlay) {
        if (null == mCurrentItem)
            return false;
        return ! mCurrentItem.id.equals(itemToPlay.id);
    }

    private void applyStoppedSoundState() {
        if (null != mCurrentItem) {
            mSoundStateChanger.setState(mCurrentItem, SoundFileState.STOPPED);
            mCurrentItem = null;
        }
    }

}
