package com.github.aakumykov.yandex_disk_monitor.file_data_source.file_name_generator;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public interface FileNameGenerator {
    String fileNameFor(CloudItem cloudItem);
    @Deprecated String fileNameFromId(String itemId);
}
