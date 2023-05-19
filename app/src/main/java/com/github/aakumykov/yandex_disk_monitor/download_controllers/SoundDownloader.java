package com.github.aakumykov.yandex_disk_monitor.download_controllers;

import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;

import com.github.aakumykov.yandex_disk_monitor.model.SoundFileInfo;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.SoundFileStateDAO;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.SoundCheckerStarter;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.SoundDownloadingStarter;

import javax.inject.Inject;

public class SoundDownloader {

    private final SoundCheckerStarter mSoundCheckerStarter;
    private final SoundDownloadingStarter mSoundDownloadingStarter;
    private final SoundFileStateDAO mSoundFileStateDAO;
    @Nullable
    private LiveData<SoundFileInfo> mSoundFileInfoLiveData;

    @Inject
    public SoundDownloader(SoundCheckerStarter soundCheckerStarter,
                           SoundDownloadingStarter soundDownloadingStarter,
                           SoundFileStateDAO soundFileStateDAO
    ) {
        mSoundCheckerStarter = soundCheckerStarter;
        mSoundDownloadingStarter = soundDownloadingStarter;
        mSoundFileStateDAO = soundFileStateDAO;
    }


    public void checkAndDownloadSoundFor(String id) {
        subscribeToSoundFileInfo(id);
    }

    private void subscribeToSoundFileInfo(final String cloudItemId) {
        mSoundFileInfoLiveData = mSoundFileStateDAO.getSoundFileInfoAsLiveData(cloudItemId);
        mSoundFileInfoLiveData.observeForever(this::onSoundFileInfoChanged);
    }

    private void unsubscribeFromSoundFileInfo() {
        if (null != mSoundFileInfoLiveData)
            mSoundFileInfoLiveData.removeObserver(this::onSoundFileInfoChanged);
    }

    private void onSoundFileInfoChanged(SoundFileInfo soundFileInfo) {
        switch (soundFileInfo.soundFileState) {
            case UNKNOWN:
            case NOT_EXISTS_LOCALLY:
                mSoundCheckerStarter.checkSoundExists(soundFileInfo);
                break;

            case EXISTS_REMOTELY:
                mSoundDownloadingStarter.loadSoundFile(soundFileInfo.id);
                break;

            default:
                unsubscribeFromSoundFileInfo();
                break;
        }
    }
}
