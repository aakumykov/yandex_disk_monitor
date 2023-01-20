package com.github.aakumykov.yandex_disk_monitor;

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
        return UUID.randomUUID().toString() + "." + mFileExtension;
    }
}
