package com.github.aakumykov.yandex_disk_monitor;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.utils.MD5;
import com.yandex.disk.rest.json.Resource;

import org.checkerframework.checker.nullness.qual.NonNull;

import java.util.Date;

public class CloudItemCreationHelper {

    public static CloudItem cloudItemFromYandexDiskResource(@NonNull Resource resource) {

        final long fetchTime = new Date().getTime();
        final String fileName = resource.getName();

        return new CloudItem(
                ItemTypeDetector.guessItemType(fileName),
                resource.getName(),
                createIdFrom(resource),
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

    public static String createIdFrom(@NonNull Resource resource) {
        return MD5.hash(resource.getName());
    }
}
