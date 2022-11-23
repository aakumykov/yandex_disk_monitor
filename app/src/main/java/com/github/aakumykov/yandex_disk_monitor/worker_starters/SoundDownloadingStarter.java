package com.github.aakumykov.yandex_disk_monitor.worker_starters;

import androidx.work.Data;
import androidx.work.ExistingWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItemSoundFileInfo;
import com.github.aakumykov.yandex_disk_monitor.workers.SoundDownloadingWorker;

public class SoundDownloadingStarter {

    public final static String TAG = ImageDownloadingStarter.class.getSimpleName();
    private final static String SOUND_INFO_DOWNLOADING_TAG = "SOUND_INFO_DOWNLOADING";
    private final WorkManager mWorkManager;


    public SoundDownloadingStarter(WorkManager workManager) {
        mWorkManager = workManager;
    }

    public void getSoundInfo(CloudItemSoundFileInfo cloudItemSoundFileInfo) {

        final Data inputData = SoundDownloadingWorker.prepareInputData(cloudItemSoundFileInfo);

        final OneTimeWorkRequest oneTimeWorkRequest = new OneTimeWorkRequest.Builder(SoundDownloadingWorker.class)
                .setInputData(inputData)
                .addTag(SOUND_INFO_DOWNLOADING_TAG)
                .build();

        mWorkManager
                .beginUniqueWork(TAG, ExistingWorkPolicy.KEEP, oneTimeWorkRequest)
                .enqueue();
    }
}
