package com.github.aakumykov.yandex_disk_monitor.recording;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public class RecordFileHelper {

    public static String getFileNameFor(CloudItem cloudItem) {
        return cloudItem.id;
    }
}
