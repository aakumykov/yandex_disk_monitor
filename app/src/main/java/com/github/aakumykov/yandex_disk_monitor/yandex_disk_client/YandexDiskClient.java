package com.github.aakumykov.yandex_disk_monitor.yandex_disk_client;

import com.github.aakumykov.yandex_disk_client.YandexDiskCloudClient;
import com.github.aakumykov.yandex_disk_monitor.CloudItemCreationHelper;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.yandex.disk.rest.json.Resource;

import javax.inject.Inject;

public class YandexDiskClient extends YandexDiskCloudClient<CloudItem> {

    @Inject
    public YandexDiskClient() {}

    @Override
    public CloudItem cloudItemToLocalItem(Resource resource) {
        return CloudItemCreationHelper.cloudItemFromYandexDiskResource(resource);
    }

    @Override
    public String cloudFileToString(Resource resource) {
        return "[Yandex.Disk file: "+resource.getName()+"]";
    }
}
