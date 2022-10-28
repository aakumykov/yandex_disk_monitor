package com.github.aakumykov.yandex_disk_monitor.download_starters;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.work.Data;
import androidx.work.ExistingWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import com.github.aakumykov.yandex_disk_monitor.constants.WorkerDataConstants;
import com.github.aakumykov.yandex_disk_monitor.enums.OpState;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItemPreviewInfo;
import com.github.aakumykov.yandex_disk_monitor.workers.PreviewDownloadingWorker;

public class PreviewDownloadStarter {

    public final static String PREVIEW_DOWNLOADING_TAG = "PREVIEW_DOWNLOADING";
    private static final String TAG = PreviewDownloadStarter.class.getSimpleName();
    private final WorkManager mWorkManager;

    public PreviewDownloadStarter(WorkManager workManager) {
        mWorkManager = workManager;
    }


    public void loadPreviewFor(@NonNull CloudItem cloudItem) {

        loadPreview(
                cloudItem.getPreviewState(),
                cloudItem.id,
                cloudItem.name,
                cloudItem.previewURL
        );
    }

    public void loadPreviewFor(@NonNull CloudItemPreviewInfo cloudItemPreviewInfo) {
        loadPreview(
                cloudItemPreviewInfo.previewState,
                cloudItemPreviewInfo.id,
                cloudItemPreviewInfo.name,
                cloudItemPreviewInfo.previewURL
        );
    }


    private void loadPreview(@NonNull OpState previewState,
                             @NonNull String itemId,
                             @NonNull String itemName,
                             @Nullable String previewURL
    ) {
        if (OpState.isBusy(previewState))
            return;

        if (null == previewURL) {
            Log.e(TAG, "previewURL is null for item: (id="+itemId+", name: "+itemName+")");
            return;
        }

        final Data inputData = new Data.Builder()
                .putString(WorkerDataConstants.SOURCE_URL, previewURL)
                .putString(WorkerDataConstants.ITEM_NAME, itemName)
                .putString(WorkerDataConstants.ITEM_ID, itemId)
                .build();

        final OneTimeWorkRequest downloadPreviewFile = new OneTimeWorkRequest
                .Builder(PreviewDownloadingWorker.class)
                .setInputData(inputData)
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
