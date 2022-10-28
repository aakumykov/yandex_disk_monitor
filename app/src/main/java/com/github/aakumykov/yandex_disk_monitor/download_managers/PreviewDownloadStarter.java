package com.github.aakumykov.yandex_disk_monitor.download_managers;

import androidx.annotation.NonNull;
import androidx.work.Data;
import androidx.work.ExistingWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import com.github.aakumykov.yandex_disk_monitor.constants.WorkerDataConstants;
import com.github.aakumykov.yandex_disk_monitor.enums.OpState;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.workers.PreviewDownloadingWorker;

public class PreviewDownloadStarter {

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
                .putString(WorkerDataConstants.ITEM_NAME, name)
                .putString(WorkerDataConstants.ITEM_ID, name)
                .build();

        final OneTimeWorkRequest downloadPreviewFile = new OneTimeWorkRequest
                .Builder(PreviewDownloadingWorker.class)
                .setInputData(inputData)
                .addTag(PREVIEW_DOWNLOADING_TAG)
                .build();

        final String uniqueWorkName = cloudItem.id;

        mWorkManager.enqueueUniqueWork(
                uniqueWorkName,
                ExistingWorkPolicy.KEEP,
                downloadPreviewFile
        );
    }
}
