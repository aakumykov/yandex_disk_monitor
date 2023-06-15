package com.github.aakumykov.yandex_disk_monitor.utils;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.ItemTypeDetector;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.yandex.disk.rest.json.Resource;

import java.util.Date;

public class YandexDiskResourceConverter {

    public static CloudItem resource2cloudItem(@NonNull Resource resource) {

        final long fetchTime = new Date().getTime();

        final String id = hashFromName(resource);

        final String fileName = resource.getName();

        return new CloudItem(
                ItemTypeDetector.guessItemType(fileName),
                resource.getName(),
                id,
                resource.isDir(),
                resource.getPublicKey(),
                resource.getPath().getPath(),
                resource.getPreview(),
                resource.getCreated().getTime(),
                resource.getModified().getTime(),
                fetchTime,
                fileName
        );
    }

    @NonNull
    private static String hashFromName(@NonNull Resource resource) {
        return MD5.hash(resource.getName());
    }
}
