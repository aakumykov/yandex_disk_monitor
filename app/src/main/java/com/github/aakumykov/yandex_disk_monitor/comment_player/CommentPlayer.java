package com.github.aakumykov.yandex_disk_monitor.comment_player;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;

import com.github.aakumykov.player_service.SoundItem;
import com.github.aakumykov.player_service.SoundPlayer;
import com.github.aakumykov.player_service.SoundPlayerCallbacks;
import com.github.aakumykov.yandex_disk_monitor.enums.SoundFileState;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.model.SoundFileInfo;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.sound_data_source.SoundLocalDataSource2;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.SoundCheckerStarter;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.SoundDownloadingStarter;

import java.io.File;
import java.io.IOException;

public class CommentPlayer implements SoundPlayerCallbacks {

    private static final String TAG = CommentPlayer.class.getSimpleName();

    private final CloudItemRepository mCloudItemRepository;

    private final SoundDownloadingStarter mSoundDownloadingStarter;
    private final SoundCheckerStarter mSoundCheckerStarter;
    private final SoundLocalDataSource2 mSoundLocalDataSource;

    private final SoundPlayerWrapper mSoundPlayerWrapper;

    @Nullable private LiveData<CloudItem> mItemLiveData;
    @Nullable private CloudItem mCurrentItem;

    public CommentPlayer(CloudItemRepository cloudItemRepository,
                         SoundDownloadingStarter soundDownloadingStarter,
                         SoundCheckerStarter soundCheckerStarter,
                         SoundLocalDataSource2 soundLocalDataSource,
                         SoundPlayerWrapper soundPlayerWrapper
    ) {
        mSoundDownloadingStarter = soundDownloadingStarter;
        mSoundCheckerStarter = soundCheckerStarter;
        mSoundLocalDataSource = soundLocalDataSource;
        mCloudItemRepository = cloudItemRepository;
        mSoundPlayerWrapper = soundPlayerWrapper;

//        soundPlayer().setCallbacks(this);
    }


    public void play(@NonNull CloudItem cloudItem) {

        mCurrentItem = cloudItem;

        final SoundFileState soundFileState = cloudItem.getSoundFileState();

        if (SoundFileState.existsLocally(soundFileState))
            playSoundFromItem(cloudItem);
        else
            downloadSoundFromItem(cloudItem);
    }

    private void downloadSoundFromItem(CloudItem cloudItem) {
        // TODO: подписываться именно на "звук"
        subscribeToCloudItem(cloudItem);
        mSoundDownloadingStarter.loadSoundFile(cloudItem.id);
    }

    // TODO: подписываться только на "звук"
    private void subscribeToCloudItem(CloudItem cloudItem) {
        mItemLiveData = mCloudItemRepository.getItemAsLiveData(cloudItem.id);
        mItemLiveData.observeForever(this::onCloudItemChanged);
    }

    private void unsubscribeFromCloudItem() {
        if (null != mItemLiveData)
            mItemLiveData.removeObserver(this::onCloudItemChanged);
    }

    private void onCloudItemChanged(CloudItem cloudItem) {

        final SoundFileState soundFileState = cloudItem.getSoundFileState();

        switch (soundFileState) {
            case EXISTS_LOCALLY:
            case EXISTS_BOTH:
                playSoundFromItem(cloudItem);
                break;

            default:
                // TODO: возвращать ошибку
                Log.d(TAG, "onCloudItemChanged()");
        }
    }



    public void stop() {
        // FIXME: ?
        mSoundPlayerWrapper.getSoundPlayer().stop();
        unsubscribeFromCloudItem();
        mCurrentItem = null;
    }



    private void playSoundFile(CloudItem cloudItem) {
        try {
            final File soundFile = mSoundLocalDataSource.getSoundFile(cloudItem);
            final boolean fileExists = soundFile.exists();
            Log.d(TAG, "playSoundFile()");
        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void startDownloadingSound(CloudItem cloudItem) {
        mSoundDownloadingStarter.loadSoundFile(cloudItem.id);
    }

    private void startCheckingSound(CloudItem cloudItem) {
        mSoundCheckerStarter.checkSoundExists(new SoundFileInfo(cloudItem));
    }

    private void publishSoundFileState(String itemId, SoundFileState soundFileState) {
        mCloudItemRepository.setSoundFileState(itemId, soundFileState);
    }


    public void pause() {
        if (soundPlayer().isPlaying())
            soundPlayer().pause();
    }

    public void resume() {
        if (soundPlayer().isPaused())
            soundPlayer().resume();
    }


    // FIXME: как возвращать ошибку?

    private void playSoundFromItem(CloudItem cloudItem) {
        try {
            final File file = mSoundLocalDataSource.getSoundFile(cloudItem);
            final SoundItem soundItem = new SoundItem(file);
            soundPlayer().play(soundItem);
        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }

    public boolean isPlaying() {
        return soundPlayer().isPlaying();
    }

    public boolean isPaused() {
        return soundPlayer().isPaused();
    }


    // SoundPlayerCallbacks
    @Override
    public void onPlay(@Nullable SoundItem soundItem) {
        setSoundFileState(SoundFileState.PLAYING);
    }

    @Override
    public void onResume(@Nullable SoundItem soundItem) {
        setSoundFileState(SoundFileState.PLAYING);
    }

    @Override
    public void onPause(@Nullable SoundItem soundItem) {
        setSoundFileState(SoundFileState.PAUSED);
    }

    @Override
    public void onStop() {
        setSoundFileState(SoundFileState.STOPPED);
    }

    @Override
    public void onError(@Nullable SoundItem soundItem, @NonNull Throwable throwable) {
        setSoundFileState(SoundFileState.PLAYING_ERROR);
    }


    private void setSoundFileState(SoundFileState soundFileState) {

        if (null == mCurrentItem) {
            Log.e(TAG, "Current cloudItem is null");
            return;
        }

        mCloudItemRepository.setSoundFileState(mCurrentItem.id, soundFileState);
    }


    private SoundPlayer soundPlayer() {
        return mSoundPlayerWrapper.getSoundPlayer();
    }
}
