package com.github.aakumykov.yandex_disk_monitor.worker_starters;

import androidx.annotation.NonNull;
import androidx.work.Data;
import androidx.work.ExistingWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import com.github.aakumykov.yandex_disk_monitor.config.WorkerDataConfig;
import com.github.aakumykov.yandex_disk_monitor.enums.OpState;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.model.ImageInfo;
import com.github.aakumykov.yandex_disk_monitor.other.WorkerHelper;
import com.github.aakumykov.yandex_disk_monitor.workers.ImageDownloadingWorker;
import com.github.aakumykov.yandex_disk_monitor.workers.SphericImageDetectingWorker;

public class ImageDownloadingStarter extends WorkerStarter {

    public final static String TAG = ImageDownloadingStarter.class.getSimpleName();
    private final static String IMAGE_DOWNLOADING_TAG = "IMAGE_DOWNLOADING";
    private final static String SPHERIC_IMAGE_DETECTING_TAG = "SPHERIC_IMAGE_DETECTING";

    public ImageDownloadingStarter(WorkManager workManager) {
        super(workManager);
    }


    public void loadImageFor(@NonNull CloudItem cloudItem) {

        if (OpState.isBusy(cloudItem.getImageState()))
            return;

        if (!cloudItem.hasDownloadLink())
            return;

        loadImage(cloudItem.name, cloudItem.getDownloadLink(), cloudItem.fileName);
    }


    public void loadImageFor(@NonNull ImageInfo imageInfo) {
        loadImage(imageInfo.name,
                imageInfo.downloadLink,
                imageInfo.fileName);
    }

    public void loadImage(@NonNull String imageName,
                           @NonNull String downloadLink,
                           @NonNull String fileName) {

        final Data inputData = new Data.Builder()
                .putString(WorkerDataConfig.ITEM_NAME, imageName)
                .putString(WorkerDataConfig.SOURCE_URL, downloadLink)
                .putString(WorkerDataConfig.TARGET_FILE_PATH, fileName)
                .build();

        final OneTimeWorkRequest imageDownloadingWorkRequest =
                new OneTimeWorkRequest.Builder(ImageDownloadingWorker.class)
                        .setInputData(inputData)
                        .setConstraints(WorkerHelper.networkRequiredConstraint())
                        .addTag(IMAGE_DOWNLOADING_TAG)
                        .build();

        final OneTimeWorkRequest sphericImageDetectingWorkRequest =
                new OneTimeWorkRequest.Builder(SphericImageDetectingWorker.class)
                        .addTag(SPHERIC_IMAGE_DETECTING_TAG)
                        .build();

        mWorkManager
                .beginUniqueWork(TAG, ExistingWorkPolicy.KEEP, imageDownloadingWorkRequest)
                .then(sphericImageDetectingWorkRequest)
                .enqueue();
    }


}
