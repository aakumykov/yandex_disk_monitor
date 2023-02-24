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

        // Слушателя нужно создавать именно так. Если указать this::onPlayerStateChanged в месте подписки,
        // создастся анонимный класс, который не получится потом отписать.
        mPlayerStateObserver = new Observer<PlayerState>() {
            @Override
            public void onChanged(PlayerState playerState) {
                onPlayerStateChanged(playerState);
            }
        };
    }


    /*public void setSoundPlayer(@NonNull SoundPlayer soundPlayer) {
        mSoundPlayer = soundPlayer;
        mSoundPlayer.getPlayerState().observeForever(mPlayerStateObserver);
    }

    public void unsetSoundPlayer() {
        if (null == mSoundPlayer)
            throwThereIsNoSoundPlayer();

        mSoundPlayer.getPlayerState().removeObserver(mPlayerStateObserver);
        mSoundPlayer = null;
    }*/


    public void play(@NonNull CloudItem cloudItem) {

        if (null == mSoundPlayer) {
            Log.e(TAG, "SoundPlayer is null");
            return; }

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

    public void pause() {
        if (null != mSoundPlayer)
            mSoundPlayer.pause();
    }

    public void resume() {
        if (null != mSoundPlayer)
            mSoundPlayer.resume();
    }

    public void stop() {
        if (null != mSoundPlayer)
            mSoundPlayer.stop();
    }


    public boolean isPlaying() {
        return null != mSoundPlayer && mSoundPlayer.isPlaying();
    }

    public boolean isPaused() {
        return null != mSoundPlayer && mSoundPlayer.isPaused();
    }

    public LiveData<PlayerState> getPlayerState() {
        if (null == mSoundPlayer)
            throwThereIsNoSoundPlayer();
        return mSoundPlayer.getPlayerState();
    }


    private void onPlayerStateChanged(PlayerState playerState) {

        if (null == mCurrentItem)
            return;

        switch (playerState) {
            case PLAYING:
            case RESUMED:
                mSoundStateChanger.setSoundState(mCurrentItem, SoundFileState.PLAYING);
                break;

            case PAUSED:
                mSoundStateChanger.setSoundState(mCurrentItem, SoundFileState.PAUSED);
                break;

            case STOPPED:
                mSoundStateChanger.setSoundState(mCurrentItem, SoundFileState.STOPPED);
                break;

            case ERROR:
                mSoundStateChanger.setSoundState(mCurrentItem, SoundFileState.PLAYING_ERROR);
                break;

            default:
                // TODO: mSoundStateChanger.setSoundState(mCurrentItem, SoundFileState.STOPPED);
                break;
        }
    }


    private void throwThereIsNoSoundPlayer() throws IllegalStateException{
        throw new IllegalStateException("SoundPlayer field is null. You must invoke 'setSoundPlayer()' first.");
    }


    // SoundPlayer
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

    @Nullable @Override
    public SoundItem getCurrentItem() {
        return mSoundPlayer.getCurrentItem();
    }

    @NonNull @Override
    public PlayerState getCurrentState() {
        return mSoundPlayer.getCurrentState();
    }


}
