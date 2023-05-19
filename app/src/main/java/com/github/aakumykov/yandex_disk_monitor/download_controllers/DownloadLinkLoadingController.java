package com.github.aakumykov.yandex_disk_monitor.download_controllers;

import androidx.lifecycle.LifecycleOwner;

import com.github.aakumykov.yandex_disk_monitor.model.DownloadLinkInfo;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.DownloadLinkLoadingStarter;

import java.util.List;

public class DownloadLinkLoadingController {

    private final LifecycleOwner mLifecycleOwner;
    private final CloudItemRepository mCloudItemRepository;
    private final DownloadLinkLoadingStarter mDownloadLinkLoadingStarter;

    public DownloadLinkLoadingController(LifecycleOwner lifecycleOwner,
                                         CloudItemRepository cloudItemRepository,
                                         DownloadLinkLoadingStarter downloadLinkLoadingStarter) {
        mLifecycleOwner = lifecycleOwner;
        mCloudItemRepository = cloudItemRepository;
        mDownloadLinkLoadingStarter = downloadLinkLoadingStarter;
    }

    public void start() {
        mCloudItemRepository.getDownloadLinkNeedingItems().observe(mLifecycleOwner, this::onDownloadLinkNeedingListChanged);
    }

    private void onDownloadLinkNeedingListChanged(List<DownloadLinkInfo> list) {
        for (DownloadLinkInfo downloadLinkInfo : list)
            mDownloadLinkLoadingStarter.getDownloadLinkFor(downloadLinkInfo);
    }
}
