package com.github.aakumykov.yandex_disk_monitor;

import androidx.annotation.NonNull;
import androidx.work.Data;
import androidx.work.ExistingWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import com.github.aakumykov.yandex_disk_monitor.enums.OpState;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.workers.PreviewDownloadingWorker;
import com.github.aakumykov.yandex_disk_monitor.workers.WorkerDataConstants;

public class PreviewDownloadStarter {

    public final static String WORK_NAME = "PREVIEW_DOWNLOADING";
    public final static String PREVIEW_DOWNLOADING_TAG = "PREVIEW_DOWNLOADING";
    private final WorkManager mWorkManager;

    public PreviewDownloadStarter(WorkManager workManager) {
        mWorkManager = workManager;
    }

    public void loadPreviewFor(@NonNull CloudItem cloudItem) {

        if (OpState.isBusy(cloudItem.getPreviewState()))
            return;

        if (null == cloudItem.previewURL)
            return;

        final String name = cloudItem.name;

        final Data inputData = new Data.Builder()
                .putString(WorkerDataConstants.SOURCE_URL, cloudItem.previewURL)
                .putString(WorkerDataConstants.CLOUD_ITEM_NAME, name)
                .build();

        final OneTimeWorkRequest downloadPreviewFile = new OneTimeWorkRequest
                .Builder(PreviewDownloadingWorker.class)
                .setInputData(inputData)
                .addTag(PREVIEW_DOWNLOADING_TAG)
                .build();


        mWorkManager.enqueueUniqueWork(
                WORK_NAME,
                ExistingWorkPolicy.KEEP,
                downloadPreviewFile
        );
    }
}
