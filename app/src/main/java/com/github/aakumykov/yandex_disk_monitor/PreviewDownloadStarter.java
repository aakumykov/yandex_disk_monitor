package com.github.aakumykov.yandex_disk_monitor;

import androidx.annotation.NonNull;
import androidx.work.Data;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import com.github.aakumykov.yandex_disk_monitor.enums.OpState;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.workers.CloudItemUpdateWorker;
import com.github.aakumykov.yandex_disk_monitor.workers.FileDownloadingWorker;
import com.github.aakumykov.yandex_disk_monitor.workers.FileSavingWorker;
import com.github.aakumykov.yandex_disk_monitor.workers.WorkerDataConstants;

public class PreviewDownloadStarter {

    public final static String PREVIEW_DOWNLOADING_TAG = "PREVIEW_DOWNLOADING";
    public final static String PREVIEW_SAVING_TAG = "PREVIEW_SAVING";
    private static final String CLOUD_ITEM_UPDATING_TAG = "CLOUD_ITEM_UPDATING";
    private final WorkManager mWorkManager;

    public PreviewDownloadStarter(WorkManager workManager) {
        mWorkManager = workManager;
    }

    public void loadPreviewFor(@NonNull CloudItem cloudItem) {

        if (OpState.isBusy(cloudItem.getPreviewState()))
            return;

        if (null == cloudItem.previewURL)
            return;

        final Data inputData = new Data.Builder()
                .putString(WorkerDataConstants.SOURCE_URL, cloudItem.previewURL)
                .build();

        final OneTimeWorkRequest downloadPreviewFile = new OneTimeWorkRequest
                .Builder(FileDownloadingWorker.class)
                .setInputData(inputData)
                .addTag(PREVIEW_DOWNLOADING_TAG)
                .build();

        final OneTimeWorkRequest savePreviewFile = new OneTimeWorkRequest
                .Builder(FileSavingWorker.class)
                .addTag(PREVIEW_SAVING_TAG)
                .build();

        final OneTimeWorkRequest updateCloudItem = new OneTimeWorkRequest
                .Builder(CloudItemUpdateWorker.class)
                .addTag(CLOUD_ITEM_UPDATING_TAG)
                .build();

        mWorkManager
                .then(downloadPreviewFile)
                .then(savePreviewFile)
                .then(updateCloudItem)
                .enqueue();
    }
}
