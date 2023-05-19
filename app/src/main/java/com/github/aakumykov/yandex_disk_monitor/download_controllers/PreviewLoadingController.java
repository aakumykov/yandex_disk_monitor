package com.github.aakumykov.yandex_disk_monitor.download_controllers;

import androidx.lifecycle.LifecycleOwner;

import com.github.aakumykov.yandex_disk_monitor.model.PreviewInfo;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.PreviewDownloadStarter;

import java.util.List;

public class PreviewLoadingController {

    private final LifecycleOwner mLifecycleOwner;
    private final PreviewDownloadStarter mPreviewDownloadStarter;
    private final CloudItemRepository mCloudItemRepository;

    public PreviewLoadingController(LifecycleOwner lifecycleOwner, PreviewDownloadStarter previewDownloadStarter,
                                    CloudItemRepository cloudItemRepository) {
        mLifecycleOwner = lifecycleOwner;
        mPreviewDownloadStarter = previewDownloadStarter;
        mCloudItemRepository = cloudItemRepository;
    }

    public void start() {
        mCloudItemRepository.getPreviewNeedingItems().observe(mLifecycleOwner, this::onPreviewNeedingListChanged);
    }

    private void onPreviewNeedingListChanged(List<PreviewInfo> previewInfoList) {
        for (PreviewInfo previewInfo : previewInfoList)
            mPreviewDownloadStarter.loadPreviewFor(previewInfo);
    }
}
