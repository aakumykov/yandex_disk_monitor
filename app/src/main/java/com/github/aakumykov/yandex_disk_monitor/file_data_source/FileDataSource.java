package com.github.aakumykov.yandex_disk_monitor.file_data_source;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;

public interface FileDataSource {
    boolean hasFileFor(@NotNull CloudItem cloudItem);
    File putFile(@NonNull File sourceFile, @NonNull CloudItem targetCloudItem) throws IOException;
    File getFileFor(@NonNull CloudItem targetCloudItem) throws FileNotFoundException;
    void deleteFile(@NonNull CloudItem targetCloudItem) throws IOException;
}
