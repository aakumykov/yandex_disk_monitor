package com.github.aakumykov.yandex_disk_monitor.download_starters;

import androidx.annotation.NonNull;
import androidx.work.Data;
import androidx.work.ExistingWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import com.github.aakumykov.yandex_disk_monitor.constants.WorkerDataConstants;
import com.github.aakumykov.yandex_disk_monitor.enums.OpState;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.workers.ImageDownloadingWorker;

public class ImageDownloadingStarter {

    public final static String TAG = ImageDownloadingStarter.class.getSimpleName();
    private final WorkManager mWorkManager;

    public ImageDownloadingStarter(WorkManager workManager) {
        mWorkManager = workManager;
    }

    public void loadImageFor(@NonNull CloudItem cloudItem) {

        if (OpState.isBusy(cloudItem.getImageState()))
            return;

        if (!cloudItem.hasDownloadLink())
            return;

        final Data inputData = new Data.Builder()
                .putString(WorkerDataConstants.ITEM_NAME, cloudItem.name)
                .putString(WorkerDataConstants.SOURCE_URL, cloudItem.getDownloadLink())
                .putString(WorkerDataConstants.FILE_NAME, cloudItem.fileName)
                .build();

        final OneTimeWorkRequest oneTimeWorkRequest =
                new OneTimeWorkRequest.Builder(ImageDownloadingWorker.class)
                        .setInputData(inputData)
                        .build();

        mWorkManager
                .beginUniqueWork(TAG, ExistingWorkPolicy.KEEP, oneTimeWorkRequest)
                .enqueue();
    }
}
