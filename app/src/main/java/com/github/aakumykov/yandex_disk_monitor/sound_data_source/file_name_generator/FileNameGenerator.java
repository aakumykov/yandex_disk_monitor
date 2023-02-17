package com.github.aakumykov.yandex_disk_monitor.sound_data_source.file_name_generator;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public interface FileNameGenerator {
    String fileNameFor(CloudItem cloudItem);
    String fileNameFromId(String itemId);
}
