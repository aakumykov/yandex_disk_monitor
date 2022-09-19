package com.github.aakumykov.yandex_disk_monitor.workers;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.google.gson.Gson;

public class CloudItemGsonHelper {

    private final Gson mGson = new Gson();

    public String toJson(CloudItem cloudItem) {
        return mGson.toJson(cloudItem);
    }
}
