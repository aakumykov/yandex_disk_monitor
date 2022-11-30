package com.github.aakumykov.yandex_disk_monitor.worker_starters;

import androidx.work.Data;
import androidx.work.ExistingWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import com.github.aakumykov.yandex_disk_monitor.config.WorkerDataConfig;
import com.github.aakumykov.yandex_disk_monitor.data_sources.SoundRemoteDataSource;
import com.github.aakumykov.yandex_disk_monitor.other.WorkerHelper;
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

    public void loadSoundFile(String itemId) {

        final Data inputData = new Data.Builder()
                .putString(WorkerDataConfig.ITEM_ID, itemId)
                .build();

        final OneTimeWorkRequest oneTimeWorkRequest = new OneTimeWorkRequest
                .Builder(SoundDownloadingWorker.class)
                .setInputData(inputData)
                .setConstraints(WorkerHelper.networkRequiredConstraint())
                .addTag(SOUND_INFO_DOWNLOADING_TAG)
                .build();

        mWorkManager
                .beginUniqueWork(TAG, ExistingWorkPolicy.KEEP, oneTimeWorkRequest)
                .enqueue();
    }
}
