package com.github.aakumykov.yandex_disk_monitor.cloud_adapters.yandex_disk;

import static com.github.aakumykov.argument_utils.ArgumentUtils.checkNotNull;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class YandexDiskRequestParams {

    @NonNull public final String resourceKey;
    @Nullable public final String path;

    public YandexDiskRequestParams(@NonNull String resourceKey, @Nullable String path) {
        this.resourceKey = checkNotNull(resourceKey);
        this.path = path;
    }

    public YandexDiskRequestParams(@NonNull String resourceKey) {
        this.resourceKey = checkNotNull(resourceKey);
        this.path = null;
    }

    @Override
    public String toString() {
        return "YandexDiskRequestParams{" +
                "resourceKey='" + resourceKey + '\'' +
                ", path='" + path + '\'' +
                '}';
    }
}
