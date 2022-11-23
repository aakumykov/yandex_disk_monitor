package com.github.aakumykov.yandex_disk_monitor.worker_starters;

import androidx.work.Data;
import androidx.work.ExistingWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItemSoundInfo;
import com.github.aakumykov.yandex_disk_monitor.workers.SoundInfoDownloadingWorker;

public class SoundInfoDownloadingStarter {

    public final static String TAG = ImageDownloadingStarter.class.getSimpleName();
    private final static String SOUND_INFO_DOWNLOADING_TAG = "SOUND_INFO_DOWNLOADING";
    private final WorkManager mWorkManager;


    public SoundInfoDownloadingStarter(WorkManager workManager) {
        mWorkManager = workManager;
    }

    public void getSoundInfo(CloudItemSoundInfo cloudItemSoundInfo) {

        final Data inputData = SoundInfoDownloadingWorker.prepareInputData(cloudItemSoundInfo);

        final OneTimeWorkRequest oneTimeWorkRequest = new OneTimeWorkRequest.Builder(SoundInfoDownloadingWorker.class)
                .setInputData(inputData)
                .addTag(SOUND_INFO_DOWNLOADING_TAG)
                .build();

        mWorkManager
                .beginUniqueWork(TAG, ExistingWorkPolicy.KEEP, oneTimeWorkRequest)
                .enqueue();
    }
}
