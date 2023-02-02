package com.github.aakumykov.yandex_disk_monitor.comment_player;

import android.util.Log;

import androidx.annotation.NonNull;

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

import org.greenrobot.eventbus.EventBus;

import java.io.File;
import java.io.IOException;
import java.util.concurrent.atomic.AtomicBoolean;

public class CommentPlayer implements SoundPlayerCallbacks {

    private static final String TAG = CommentPlayer.class.getSimpleName();
    private final SoundDownloadingStarter mSoundDownloadingStarter;
    private final SoundCheckerStarter mSoundCheckerStarter;
    private final CloudItemRepository mCloudItemRepository;
    private final SoundLocalDataSource2 mSoundLocalDataSource;
    private final SoundPlayer mSoundPlayer;
    private final EventBus mEventBus;
    private final AtomicBoolean mIsBound = new AtomicBoolean(false);

    public CommentPlayer(SoundDownloadingStarter soundDownloadingStarter,
                         SoundCheckerStarter soundCheckerStarter,
                         SoundLocalDataSource2 soundLocalDataSource,
                         CloudItemRepository cloudItemRepository,
                         SoundPlayer soundPlayer,
                         EventBus eventBus
    ) {
        mSoundDownloadingStarter = soundDownloadingStarter;
        mSoundCheckerStarter = soundCheckerStarter;
        mSoundLocalDataSource = soundLocalDataSource;
        mCloudItemRepository = cloudItemRepository;
        mSoundPlayer = soundPlayer;
        mEventBus = eventBus;
    }


    public void bind() {
//        mEventBus.register(this);
        mIsBound.set(true);
    }

    public void unbind() {
//        mEventBus.unregister(this);
        mIsBound.set(false);
    }


    public void play(@NonNull CloudItem cloudItem) {
        /*if (SoundFileState.existsLocally(cloudItem.getSoundFileState()))
            playSoundFromItem(cloudItem);
        else
            downloadAndPlay(cloudItem);*/

        final SoundFileState soundFileState = cloudItem.getSoundFileState();

        switch (soundFileState) {
            case EXISTS_BOTH:
            case EXISTS_LOCALLY:
                playSoundFile(cloudItem);
                break;

            case EXISTS_REMOTELY:
                startDownloadingSound(cloudItem);
                break;

            case UNKNOWN:
                startCheckingSound(cloudItem);
                break;

            default:
                publishSoundFileState(soundFileState);
        }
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

    private void publishSoundFileState(SoundFileState soundFileState) {
        mEventBus.post(soundFileState);
    }


    public void pause() {
        if (mSoundPlayer.isPlaying())
            mSoundPlayer.pause();
    }

    public void resume() {
        if (mSoundPlayer.isPaused())
            mSoundPlayer.resume();
    }

    public void stop() {
        mSoundPlayer.stop();
    }

    // FIXME: как возвращать ошибку?

    private void playSoundFromItem(CloudItem cloudItem) {
        try {
            final File file = mSoundLocalDataSource.getSoundFile(cloudItem);
            final SoundItem soundItem = new SoundItem(file);
            mSoundPlayer.play(soundItem);
        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void downloadAndPlay(CloudItem cloudItem) {
        mCloudItemRepository.getItemAsLiveData(cloudItem.id).observeForever(this::onCloudItemStateChanged);
    }

    private void onCloudItemStateChanged(CloudItem cloudItem) {

        final SoundFileState soundFileState = cloudItem.getSoundFileState();

        switch (soundFileState) {
            case EXISTS_LOCALLY:
            case EXISTS_BOTH:
                playSoundFromItem(cloudItem);
                break;

            case EXISTS_REMOTELY:
                mSoundDownloadingStarter.loadSoundFile(cloudItem.id);
                break;

            default:
                // TODO: возвращать ошибку
                Log.d(TAG, "onCloudItemStateChanged()");
        }
    }
}
