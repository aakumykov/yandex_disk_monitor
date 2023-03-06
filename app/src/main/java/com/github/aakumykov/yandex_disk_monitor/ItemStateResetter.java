package com.github.aakumykov.yandex_disk_monitor;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;

import javax.inject.Inject;

public class ItemStateResetter {

    private final CloudItemRepository mCloudItemRepository;

    @Inject
    public ItemStateResetter(CloudItemRepository cloudItemRepository) {
        mCloudItemRepository = cloudItemRepository;
    }

    public void resetItemState(CloudItem cloudItem) {
        mCloudItemRepository.resetItemState(cloudItem);
    }
}
