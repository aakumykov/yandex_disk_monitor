package com.github.aakumykov.yandex_disk_monitor.worker_starters;

import androidx.annotation.NonNull;
import androidx.work.Data;
import androidx.work.ExistingWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import com.github.aakumykov.yandex_disk_monitor.config.WorkerDataConfig;
import com.github.aakumykov.yandex_disk_monitor.enums.OpState;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItemImageInfo;
import com.github.aakumykov.yandex_disk_monitor.other.WorkerHelper;
import com.github.aakumykov.yandex_disk_monitor.workers.ImageDownloadingWorker;

public class ImageDownloadingStarter {

    public final static String TAG = ImageDownloadingStarter.class.getSimpleName();
    private final static String IMAGE_DOWNLOADING_TAG = "IMAGE_DOWNLOADING";
    private final WorkManager mWorkManager;

    public ImageDownloadingStarter(WorkManager workManager) {
        mWorkManager = workManager;
    }


    public void loadImageFor(@NonNull CloudItem cloudItem) {

        if (OpState.isBusy(cloudItem.getImageState()))
            return;

        if (!cloudItem.hasDownloadLink())
            return;

        loadImage(cloudItem.name, cloudItem.getDownloadLink(), cloudItem.fileName);
    }


    public void loadImageFor(@NonNull CloudItemImageInfo cloudItemImageInfo) {

        loadImage(cloudItemImageInfo.name,
                cloudItemImageInfo.downloadLink,
                cloudItemImageInfo.fileName);
    }


    private void loadImage(@NonNull String imageName,
                           @NonNull String downloadLink,
                           @NonNull String fileName) {

        final Data inputData = new Data.Builder()
                .putString(WorkerDataConfig.ITEM_NAME, imageName)
                .putString(WorkerDataConfig.SOURCE_URL, downloadLink)
                .putString(WorkerDataConfig.TARGET_FILE_PATH, fileName)
                .build();

        final OneTimeWorkRequest oneTimeWorkRequest =
                new OneTimeWorkRequest.Builder(ImageDownloadingWorker.class)
                        .setInputData(inputData)
                        .setConstraints(WorkerHelper.networkRequiredConstraint())
                        .addTag(IMAGE_DOWNLOADING_TAG)
                        .build();

        mWorkManager
                .beginUniqueWork(TAG, ExistingWorkPolicy.KEEP, oneTimeWorkRequest)
                .enqueue();
    }
}
