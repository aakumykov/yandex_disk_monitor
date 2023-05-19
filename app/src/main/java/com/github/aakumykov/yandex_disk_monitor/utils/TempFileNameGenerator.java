package com.github.aakumykov.yandex_disk_monitor.utils;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.sound_data_source.file_name_generator.FileNameGenerator;

import java.util.UUID;

public class TempFileNameGenerator implements FileNameGenerator {

    private final String mFileExtension;

    public TempFileNameGenerator(String fileExtension) {
        mFileExtension = fileExtension;
    }

    @Override
    public String fileNameFor(CloudItem cloudItem) {
        return randomFileName();
    }

    @Override
    public String fileNameFromId(String itemId) {
        return randomFileName();
    }

    private String randomFileName() {
        return UUID.randomUUID().toString() + "." + mFileExtension;
    }
}
