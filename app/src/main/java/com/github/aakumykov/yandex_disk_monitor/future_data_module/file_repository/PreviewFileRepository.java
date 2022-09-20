package com.github.aakumykov.yandex_disk_monitor.future_data_module.file_repository;

import androidx.annotation.NonNull;

import java.io.File;

public class PreviewFileRepository extends BasicFileRepository {

    public PreviewFileRepository(@NonNull File rootDir) {
        super(rootDir);
    }
}
