package com.github.aakumykov.yandex_disk_monitor.repository;

import com.github.aakumykov.yandex_disk_monitor.dagger2.annotations.AppScope;
import com.github.aakumykov.yandex_disk_monitor.repository.room.CloudItemErrorSettingDAO;

import javax.inject.Inject;

@AppScope
public class CloudItemDatabaseErrorWriter {

    private final CloudItemErrorSettingDAO mCloudItemErrorSettingDAO;

    @Inject
    public CloudItemDatabaseErrorWriter(CloudItemErrorSettingDAO cloudItemErrorSettingDAO) {
        mCloudItemErrorSettingDAO = cloudItemErrorSettingDAO;
    }

    public void setPreviewError(String itemId, String errorMsg) {
        mCloudItemErrorSettingDAO.setPreviewError(itemId, errorMsg);
    }
}
