package com.github.aakumykov.yandex_disk_monitor.cloud_adapters.yandex_disk;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class YandexDiskGetListRequestParams {

    @NonNull public final String resourceKey;
    @Nullable public final String pathInsideResource;

    public YandexDiskGetListRequestParams(@NonNull String resourceKey, @Nullable String pathInsideResource) {
        this.resourceKey = resourceKey;
        this.pathInsideResource = pathInsideResource;
    }
}
