package com.github.aakumykov.yandex_disk_monitor.workers;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_client.YandexDiskCloudClient;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.yandex.disk.rest.json.Resource;

public class MyYandexDiskClient extends YandexDiskCloudClient<CloudItem> {

    public MyYandexDiskClient(@NonNull String publicResourceKey) {
        super(publicResourceKey);
    }

    @Override
    public CloudItem cloudItemToLocalItem(Resource resource) {
        return null;
    }
}
