package com.github.aakumykov.yandex_disk_monitor.data_sources;

import com.github.aakumykov.yandex_disk_monitor.file_data_source.AbstractFileLocalDataSource;
import com.github.aakumykov.yandex_disk_monitor.file_data_source.file_name_generator.FileNameGenerator;

import java.io.File;

public class VideoLocalDataSource extends AbstractFileLocalDataSource {

    public VideoLocalDataSource(File baseDir, FileNameGenerator fileNameGenerator) {
        super(baseDir, fileNameGenerator);
    }
}
