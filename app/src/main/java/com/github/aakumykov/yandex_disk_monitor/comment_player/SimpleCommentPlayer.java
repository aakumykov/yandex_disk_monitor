package com.github.aakumykov.yandex_disk_monitor.comment_player;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;

import com.github.aakumykov.sound_player_api.PlayerState;
import com.github.aakumykov.sound_player_api.SoundPlayer;
import com.github.aakumykov.yandex_disk_monitor.SoundStateChanger;
import com.github.aakumykov.yandex_disk_monitor.enums.SoundFileState;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.other.SoundFile;
import com.github.aakumykov.yandex_disk_monitor.sound_data_source.SoundLocalDataSource2;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;

import java.io.File;
import java.io.IOException;

import javax.inject.Inject;

public class SimpleCommentPlayer {

    private static final String TAG = SimpleCommentPlayer.class.getSimpleName();
    private final SoundLocalDataSource2 mSoundLocalDataSource;
    private final SoundStateChanger mSoundStateChanger;
    @Nullable private SoundPlayer mSoundPlayer;
    @Nullable private CloudItem mCurrentItem;

    @Inject
    public SimpleCommentPlayer(SoundLocalDataSource2 soundLocalDataSource, SoundStateChanger soundStateChanger) {
        mSoundLocalDataSource = soundLocalDataSource;
        mSoundStateChanger = soundStateChanger;
    }


    public void setSoundPlayer(@NonNull SoundPlayer soundPlayer) {
        mSoundPlayer = soundPlayer;
        soundPlayer.getPlayerState().observeForever(this::onPlayerStateChanged);
    }

    public void unsetSoundPlayer() {
        mSoundPlayer = null;
    }


    public void play(@NonNull CloudItem cloudItem) {

        if (null == mSoundPlayer) {
            Log.e(TAG, "SoundPlayer is null");
            return;
        }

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
            throw new IllegalStateException("SoundPlayer is null");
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
                break;
        }
    }

}
