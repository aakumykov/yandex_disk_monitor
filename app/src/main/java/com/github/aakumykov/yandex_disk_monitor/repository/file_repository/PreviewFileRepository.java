package com.github.aakumykov.yandex_disk_monitor.repository.file_repository;

import androidx.annotation.NonNull;

import java.io.File;

public class PreviewFileRepository extends BasicFileRepository {

    private static volatile PreviewFileRepository sOurInstance;

    public synchronized static PreviewFileRepository getInstance(@NonNull File previewDir) {
        if (null == sOurInstance)
            sOurInstance = new PreviewFileRepository(previewDir);
        return sOurInstance;
    }

    private PreviewFileRepository(@NonNull File rootDir) {
        super(rootDir);
    }

}
