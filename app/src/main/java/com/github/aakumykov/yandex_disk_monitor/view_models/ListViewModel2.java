package com.github.aakumykov.yandex_disk_monitor.view_models;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.github.aakumykov.yandex_disk_monitor.enums.SortingMode;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;

import java.util.List;

public class ListViewModel2 extends ViewModel {

    private final CloudItemRepository mCloudItemRepository;

    public ListViewModel2(CloudItemRepository cloudItemRepository) {
        mCloudItemRepository = cloudItemRepository;
    }

    public LiveData<List<CloudItem>> getList() {
        return mCloudItemRepository.getAllItems(SortingMode.TIME_REVERSE);
    }
}
