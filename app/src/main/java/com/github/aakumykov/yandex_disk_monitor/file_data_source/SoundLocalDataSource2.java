package com.github.aakumykov.yandex_disk_monitor.file_data_source;

import com.github.aakumykov.yandex_disk_monitor.file_data_source.file_name_generator.FileNameGenerator;

import java.io.File;

public class SoundLocalDataSource2 extends AbstractFileLocalDataSource {

    public SoundLocalDataSource2(File soundCacheDir, FileNameGenerator fileNameGenerator) {
        super(soundCacheDir, fileNameGenerator);
    }
}
