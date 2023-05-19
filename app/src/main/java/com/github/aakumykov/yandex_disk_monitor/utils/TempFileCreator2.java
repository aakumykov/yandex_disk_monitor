package com.github.aakumykov.yandex_disk_monitor.utils;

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

        prepareDirs();

        final File file = new File(mTempDir, mTempFileNameGenerator.fileNameFor(cloudItem));
        if (file.createNewFile())
            return file;
        else
            throw new IOException("Не удалось создать файл '"+file.getAbsolutePath()+"'");
    }

    private void prepareDirs() throws IOException {
        if (!mTempDir.exists())
            if (!mTempDir.mkdirs())
                throw new IOException("Ошибка создания каталога '"+mTempDir.getAbsolutePath()+"'");
    }
}
