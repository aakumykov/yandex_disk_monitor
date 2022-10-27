package com.github.aakumykov.yandex_disk_monitor.download_managers;

import androidx.annotation.NonNull;
import androidx.work.WorkManager;

import com.github.aakumykov.yandex_disk_monitor.enums.OpState;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public class DownloadLinkLoadingStarter {

    public final static String DOWNLOAD_LINK_GETTING_TAG = "DOWNLOAD_LINK_GETTING";
    private final WorkManager mWorkManager;

    public DownloadLinkLoadingStarter(WorkManager workManager) {
        mWorkManager = workManager;
    }

    public void getDownloadLinkFor(@NonNull CloudItem cloudItem) {

        if (OpState.isBusy(cloudItem.getDownloadLinkState()))
            return;


    }
}
