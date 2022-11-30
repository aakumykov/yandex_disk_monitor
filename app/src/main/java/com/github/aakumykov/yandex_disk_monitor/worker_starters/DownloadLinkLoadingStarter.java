package com.github.aakumykov.yandex_disk_monitor.worker_starters;

import static com.github.aakumykov.argument_utils.ArgumentUtils.checkNotNull;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.work.Data;
import androidx.work.ExistingWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import com.github.aakumykov.yandex_disk_monitor.config.WorkerDataConfig;
import com.github.aakumykov.yandex_disk_monitor.enums.OpState;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItemDownloadLinkInfo;
import com.github.aakumykov.yandex_disk_monitor.other.WorkerHelper;
import com.github.aakumykov.yandex_disk_monitor.workers.DownloadLinkDownloadingWorker;

public class DownloadLinkLoadingStarter {

    public final static String DOWNLOAD_LINK_GETTING_TAG = "DOWNLOAD_LINK_GETTING";
    private final WorkManager mWorkManager;

    public DownloadLinkLoadingStarter(WorkManager workManager) {
        mWorkManager = workManager;
    }


    public void getDownloadLinkFor(@NonNull CloudItem cloudItem) {
        getDownloadLink(
                cloudItem.getDownloadLinkState(),
                cloudItem.id,
                cloudItem.name,
                cloudItem.resourceKey,
                cloudItem.resourcePath
        );
    }


    public void getDownloadLinkFor(CloudItemDownloadLinkInfo cloudItemDownloadLinkInfo) {
        getDownloadLink(
                cloudItemDownloadLinkInfo.state,
                cloudItemDownloadLinkInfo.id,
                cloudItemDownloadLinkInfo.name,
                cloudItemDownloadLinkInfo.resourceKey,
                cloudItemDownloadLinkInfo.resourcePath
        );
    }


    private void getDownloadLink(@NonNull OpState state,
                                 @NonNull String itemId,
                                 @NonNull String itemName,
                                 @NonNull String resourceKey,
                                 @Nullable String resourcePath) {

        checkNotNull(state);
        checkNotNull(itemId);
        checkNotNull(itemName);
        checkNotNull(resourceKey);

        // FIXME: где корректно это проверять?
        if (OpState.isBusy(state))
            return;

        final Data inputData = new Data.Builder()
                .putString(WorkerDataConfig.ITEM_NAME, itemName)
                .putString(WorkerDataConfig.RESOURCE_KEY, resourceKey)
                .putString(WorkerDataConfig.RESOURCE_PATH, resourcePath)
                .build();

        final OneTimeWorkRequest getDownloadLinkRequest = new OneTimeWorkRequest
                .Builder(DownloadLinkDownloadingWorker.class)
                .setInputData(inputData)
                .setConstraints(WorkerHelper.networkRequiredConstraint())
                .addTag(DOWNLOAD_LINK_GETTING_TAG)
                .build();

        final String uniqueWorkName = itemId;

        mWorkManager.enqueueUniqueWork(
                uniqueWorkName,
                ExistingWorkPolicy.KEEP,
                getDownloadLinkRequest
        );
    }
}
