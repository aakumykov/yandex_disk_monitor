package com.github.aakumykov.yandex_disk_monitor.worker_starters;

import androidx.work.Data;
import androidx.work.ExistingWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import com.github.aakumykov.yandex_disk_monitor.config.WorkerDataConfig;
import com.github.aakumykov.yandex_disk_monitor.data_sources.SoundRemoteDataSource;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItemSoundFileInfo;
import com.github.aakumykov.yandex_disk_monitor.workers.SoundDownloadingWorker;

public class SoundDownloadingStarter {

    public final static String TAG = ImageDownloadingStarter.class.getSimpleName();
    private final static String SOUND_INFO_DOWNLOADING_TAG = "SOUND_INFO_DOWNLOADING";
    private final WorkManager mWorkManager;
    private final SoundRemoteDataSource mSoundRemoteDataSource;

    public SoundDownloadingStarter(WorkManager workManager, SoundRemoteDataSource soundRemoteDataSource) {
        mWorkManager = workManager;
        mSoundRemoteDataSource = soundRemoteDataSource;
    }

    public void getSoundInfo(CloudItemSoundFileInfo cloudItemSoundFileInfo) {

        final Data inputData = new Data.Builder()
                .putString(WorkerDataConfig.ITEM_NAME, cloudItemSoundFileInfo.name)
                .putString(WorkerDataConfig.ITEM_ID, cloudItemSoundFileInfo.id)
                .putString(WorkerDataConfig.REMOTE_SOUND_FILE_PATH, mSoundRemoteDataSource.getFilePathFor(cloudItemSoundFileInfo.id))
                .build();

        final OneTimeWorkRequest oneTimeWorkRequest = new OneTimeWorkRequest.Builder(SoundDownloadingWorker.class)
                .setInputData(inputData)
                .addTag(SOUND_INFO_DOWNLOADING_TAG)
                .build();

        mWorkManager
                .beginUniqueWork(TAG, ExistingWorkPolicy.KEEP, oneTimeWorkRequest)
                .enqueue();
    }
}
