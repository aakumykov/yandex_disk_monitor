package com.github.aakumykov.yandex_disk_monitor.file_repository;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.io.File;
import java.io.IOException;

public interface FileRepository {

    File putFile(@NonNull File sourceFile, @NonNull String targetFileName) throws Exception;
    @Nullable File getFile(@NonNull String name);
    boolean removeFile(@NonNull String name) throws IOException;
    void removeAllFiles() throws IOException;

    File fileFor(String fileName);

    // TODO: RxJava
    /*Completable putFile(@NonNull File file);
    Single<File> getFile(@NonNull String name);
    Completable removeFile(@NonNull String name);
    Completable removeAllFiles();*/
}
