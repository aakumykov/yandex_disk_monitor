package com.github.aakumykov.yandex_disk_monitor.download_managers;

import androidx.annotation.NonNull;
import androidx.work.Data;
import androidx.work.ExistingWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import com.github.aakumykov.yandex_disk_monitor.constants.WorkerDataConstants;
import com.github.aakumykov.yandex_disk_monitor.enums.OpState;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.workers.DownloadLinkDownloadingWorker;

public class DownloadLinkLoadingStarter {

    public final static String DOWNLOAD_LINK_GETTING_TAG = "DOWNLOAD_LINK_GETTING";
    private final WorkManager mWorkManager;

    public DownloadLinkLoadingStarter(WorkManager workManager) {
        mWorkManager = workManager;
    }

    public void getDownloadLinkFor(@NonNull CloudItem cloudItem) {

        if (OpState.isBusy(cloudItem.getDownloadLinkState()))
            return;

        final Data inputData = new Data.Builder()
                .putString(WorkerDataConstants.ITEM_NAME, cloudItem.name)
                .putString(WorkerDataConstants.RESOURCE_KEY, cloudItem.resourceKey)
                .putString(WorkerDataConstants.RESOURCE_PATH, cloudItem.resourcePath)
                .build();

        final OneTimeWorkRequest getDownloadLink = new OneTimeWorkRequest
                .Builder(DownloadLinkDownloadingWorker.class)
                .setInputData(inputData)
                .addTag(DOWNLOAD_LINK_GETTING_TAG)
                .build();

        final String uniqueWorkName = cloudItem.id;

        mWorkManager.enqueueUniqueWork(
                uniqueWorkName,
                ExistingWorkPolicy.KEEP,
                getDownloadLink
        );
    }
}
