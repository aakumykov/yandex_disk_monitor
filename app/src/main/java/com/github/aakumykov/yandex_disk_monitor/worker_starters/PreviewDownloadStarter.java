package com.github.aakumykov.yandex_disk_monitor.worker_starters;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.work.Data;
import androidx.work.ExistingWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import com.github.aakumykov.yandex_disk_monitor.config.WorkerDataConfig;
import com.github.aakumykov.yandex_disk_monitor.enums.OpState;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.model.PreviewInfo;
import com.github.aakumykov.yandex_disk_monitor.other.WorkerHelper;
import com.github.aakumykov.yandex_disk_monitor.repository.CloudItemDatabaseErrorWriter;
import com.github.aakumykov.yandex_disk_monitor.workers.PreviewDownloadingWorker;

public class PreviewDownloadStarter extends WorkerStarter {

    public static final String PREVIEW_DOWNLOADING_TAG = "PREVIEW_DOWNLOADING";
    private static final String TAG = PreviewDownloadStarter.class.getSimpleName();
    private final CloudItemDatabaseErrorWriter mCloudItemDatabaseErrorWriter;

    public PreviewDownloadStarter(WorkManager workManager,
                                  CloudItemDatabaseErrorWriter cloudItemDatabaseErrorWriter) {
        super(workManager);
        mCloudItemDatabaseErrorWriter = cloudItemDatabaseErrorWriter;
    }


    public void loadPreviewFor(@NonNull CloudItem cloudItem) {

        loadPreview(
                cloudItem.getPreviewState(),
                cloudItem.id,
                cloudItem.name,
                cloudItem.previewURL
        );
    }

    public void loadPreviewFor(@NonNull PreviewInfo previewInfo) {
        loadPreview(
                previewInfo.previewState,
                previewInfo.id,
                previewInfo.name,
                previewInfo.previewURL
        );
    }


    private void loadPreview(@NonNull OpState previewState,
                             @NonNull String itemId,
                             @NonNull String itemName,
                             @Nullable String previewURL
    ) {
        if (OpState.isBusy(previewState))
            return;

        // TODO: а если передавать в Worker null или "" и оттуда
        // писать ошибку (чтобы из единого места)?

        if (null == previewURL) {
            final String errorMsg = "previewURL is null for item: [id="+itemId+", name: "+itemName+"]";
            Log.e(TAG, errorMsg);
            mCloudItemDatabaseErrorWriter.setPreviewError(itemId, errorMsg);
            return;
        }

        final Data inputData = new Data.Builder()
                .putString(WorkerDataConfig.SOURCE_URL, previewURL)
                .putString(WorkerDataConfig.ITEM_NAME, itemName)
                .putString(WorkerDataConfig.ITEM_ID, itemId)
                .build();

        final OneTimeWorkRequest downloadPreviewFile = new OneTimeWorkRequest
                .Builder(PreviewDownloadingWorker.class)
                .setInputData(inputData)
                .setConstraints(WorkerHelper.networkRequiredConstraint())
                .addTag(PREVIEW_DOWNLOADING_TAG)
                .build();

        final String uniqueWorkName = itemId;

        mWorkManager.enqueueUniqueWork(
                uniqueWorkName,
                ExistingWorkPolicy.KEEP,
                downloadPreviewFile
        );
    }
}
