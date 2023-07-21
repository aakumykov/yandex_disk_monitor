package com.github.aakumykov.yandex_disk_monitor.file_data_source;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;

public interface FileDataSource {
    void putFile(@NonNull File sourceFile, @NonNull CloudItem targetCloudItem) throws IOException;
    File getFile(@NonNull CloudItem targetCloudItem) throws FileNotFoundException;
    void deleteFile(@NonNull CloudItem targetCloudItem) throws IOException;
}
