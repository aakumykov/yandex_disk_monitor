package com.github.aakumykov.yandex_disk_monitor;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.sound_data_source.file_name_generator.FileNameGenerator;

import java.io.File;
import java.io.IOException;

public class TempFileCreator2 {

    private final File mTempDir;
    private final FileNameGenerator mTempFileNameGenerator;

    public TempFileCreator2(File tempDir, FileNameGenerator fileNameGenerator) {
        mTempDir = tempDir;
        mTempFileNameGenerator = fileNameGenerator;
    }

    public File createTempFileFor(CloudItem cloudItem) throws IOException {
        final String fileName = mTempFileNameGenerator.fileNameFor(cloudItem);
        return File.createTempFile(fileName, "", mTempDir);
    }
}
