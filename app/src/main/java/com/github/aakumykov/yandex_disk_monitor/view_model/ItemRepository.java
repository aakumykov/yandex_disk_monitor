package com.github.aakumykov.yandex_disk_monitor.view_model;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.model.OpState;
import com.github.aakumykov.yandex_disk_monitor.room.dao.CloudItemsDAO;

public class ItemRepository {

    private final CloudItemsDAO mItemsDAO;

    public ItemRepository(CloudItemsDAO cloudItemsDAO) {
        mItemsDAO = cloudItemsDAO;
    }

    public void setPreviewState(CloudItem cloudItem, OpState opState) {
        mItemsDAO.setPreviewState(cloudItem.name, opState);
    }

    public void setPreviewFilePath(CloudItem cloudItem, String previewFilePath) {
        mItemsDAO.setPreviewFilePath(cloudItem.name, previewFilePath);
    }

    public void clearPreviewFilePath(CloudItem cloudItem) {
        mItemsDAO.setPreviewFilePath(cloudItem.name, null);
    }
}
