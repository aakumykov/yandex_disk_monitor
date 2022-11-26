package com.github.aakumykov.yandex_disk_monitor.repository.file_repository;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.github.aakumykov.yandex_disk_monitor.config.DirsConfig;

import java.io.File;

public class ImageFileRepository extends BasicFileRepository {

    @Nullable
    private static ImageFileRepository sOurInstance;

    private ImageFileRepository(@NonNull File rootDir) {
        super(rootDir);
    }

    public static ImageFileRepository getInstance(Context context) {
        if (null == sOurInstance) {
            final File imageFilesDir = new File(context.getCacheDir(), DirsConfig.IMAGE_DIR_NAME);
            sOurInstance = new ImageFileRepository(imageFilesDir);
        }
        return sOurInstance;
    }

    public boolean hasFile(String cloudItemName) {
        return false;
    }
}
