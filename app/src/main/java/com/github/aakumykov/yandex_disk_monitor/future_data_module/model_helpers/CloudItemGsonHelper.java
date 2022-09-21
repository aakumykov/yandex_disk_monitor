package com.github.aakumykov.yandex_disk_monitor.future_data_module.model_helpers;

import com.github.aakumykov.yandex_disk_monitor.future_data_module.model.CloudItem;
import com.google.gson.Gson;

public class CloudItemGsonHelper {

    private final Gson mGson = new Gson();

    public String toJson(CloudItem cloudItem) {
        return mGson.toJson(cloudItem);
    }

    public CloudItem fromJSON(String json) {
        return mGson.fromJson(json, CloudItem.class);
    }
}
