package com.github.aakumykov.yandex_disk_monitor.download_managers;

import androidx.annotation.NonNull;
import androidx.work.WorkManager;

import com.github.aakumykov.yandex_disk_monitor.enums.OpState;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public class ImageDownloadingStarter {

    public final static String IMAGE_DOWNLOADING_TAG = "IMAGE_DOWNLOADING";
    private final WorkManager mWorkManager;

    public ImageDownloadingStarter(WorkManager workManager) {
        mWorkManager = workManager;
    }

    public void loadImageFor(@NonNull CloudItem cloudItem) {

        if (OpState.isBusy(cloudItem.getImageState()))
            return;

        if (!cloudItem.hasDownloadLink())
            return;


    }
}
