package com.github.aakumykov.yandex_disk_monitor.sound_data_source.file_name_generator;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public class SoundLocalFileNameGenerator implements FileNameGenerator {

    private final String mFileExtension;

    public SoundLocalFileNameGenerator(String fileExtension) {
        mFileExtension = fileExtension;
    }

    @Override
    public String fileNameFor(CloudItem cloudItem) {
        return fileNameFromId(cloudItem.id);
    }

    @Override
    public String fileNameFromId(String itemId) {
        return itemId + "." + mFileExtension;
    }
}
