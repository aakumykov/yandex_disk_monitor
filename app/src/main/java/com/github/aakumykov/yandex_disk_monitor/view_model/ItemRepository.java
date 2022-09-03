package com.github.aakumykov.yandex_disk_monitor.view_model;

import androidx.lifecycle.LiveData;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.model.OpState;

import java.util.List;

public interface ItemRepository {


    LiveData<List<CloudItem>> getAllItems();

    void deleteAllItems();

    boolean hasItem(String itemName);

    boolean itemIsChanged(CloudItem cloudItem);

    void addItem(CloudItem cloudItem);
    // TODO: переименовать
    void update(CloudItem cloudItem);

    void setPreviewState(String itemName, OpState opState);

    void setPreviewFilePath(String itemName, String path);

    void clearPreviewFilePath(String itemName);
}
