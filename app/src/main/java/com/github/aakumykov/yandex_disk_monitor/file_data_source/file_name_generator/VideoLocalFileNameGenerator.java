package com.github.aakumykov.yandex_disk_monitor.file_data_source.file_name_generator;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public class VideoLocalFileNameGenerator implements FileNameGenerator {

    @Override
    public String fileNameFor(CloudItem cloudItem) {
        return cloudItem.fileName;
    }

    @Override
    public String fileNameFromId(String itemId) {
        throw new RuntimeException("Не используй этот метод");
    }
}
