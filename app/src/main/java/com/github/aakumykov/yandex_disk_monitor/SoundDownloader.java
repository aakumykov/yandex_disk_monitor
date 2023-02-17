package com.github.aakumykov.yandex_disk_monitor;

import androidx.lifecycle.LiveData;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.model.SoundFileInfo;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.SoundCheckerStarter;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.SoundDownloadingStarter;

import javax.inject.Inject;

public class SoundDownloader {

    private final SoundCheckerStarter mSoundCheckerStarter;
    private final SoundDownloadingStarter mSoundDownloadingStarter;
    private final SoundFileStateDAO mSoundFileStateDAO;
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

    public void downloadSoundFor(CloudItem cloudItem) {
        mSoundFileInfoLiveData = mSoundFileStateDAO.getSoundFileInfoAsLiveData(cloudItem.id);
        mSoundFileInfoLiveData.observeForever(this::onSoundFileInfoChanged);
    }

    public void release() {
        mSoundFileInfoLiveData.removeObserver(this::onSoundFileInfoChanged);
    }

    private void onSoundFileInfoChanged(SoundFileInfo soundFileInfo) {
        switch (soundFileInfo.soundFileState) {
            case UNKNOWN:
                mSoundCheckerStarter.checkSoundExists(soundFileInfo);
                break;

            case EXISTS_REMOTELY:
                mSoundDownloadingStarter.loadSoundFile(soundFileInfo.id);
                break;

            default:
                break;
        }
    }


}
