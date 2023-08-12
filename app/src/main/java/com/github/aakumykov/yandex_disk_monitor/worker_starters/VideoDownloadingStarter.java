package com.github.aakumykov.yandex_disk_monitor.worker_starters;

import androidx.work.Data;
import androidx.work.ExistingWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import com.github.aakumykov.yandex_disk_monitor.config.WorkerDataConfig;
import com.github.aakumykov.yandex_disk_monitor.other.WorkerHelper;
import com.github.aakumykov.yandex_disk_monitor.workers.VideoDownloadingWorker;

public class VideoDownloadingStarter extends WorkerStarter {

    private final static String VIDEO_DOWNLOADING_TAG = "VIDEO_DOWNLOADING_TAG";

    public VideoDownloadingStarter(WorkManager workManager) {
        super(workManager);
    }

    public void loadVideoFile(final String itemId) {

        final Data inputData = new Data.Builder()
                .putString(WorkerDataConfig.ITEM_ID, itemId)
                .build();

        final OneTimeWorkRequest oneTimeWorkRequest = new OneTimeWorkRequest
                .Builder(VideoDownloadingWorker.class)
                .setInputData(inputData)
                .setConstraints(WorkerHelper.networkRequiredConstraint())
                .addTag(VIDEO_DOWNLOADING_TAG)
                .build();

        oneTimeWorkRequest.getId()

        mWorkManager
                .beginUniqueWork(
                        itemId,
                        ExistingWorkPolicy.KEEP,
                        oneTimeWorkRequest)
                .enqueue();
    }

    public void cancelLoadingVideo(final String itemId) {
        mWorkManager.cancelUniqueWork(itemId);
    }
}
