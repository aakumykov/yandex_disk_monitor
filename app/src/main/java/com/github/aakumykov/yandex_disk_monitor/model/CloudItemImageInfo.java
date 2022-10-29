package com.github.aakumykov.yandex_disk_monitor.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.ColumnInfo;

public class CloudItemImageInfo {

    @NonNull
    public final String id;

    @NonNull
    public final String name;

    @NonNull
    @ColumnInfo(name = "download_link")
    public final String downloadLink;

    @NonNull
    @ColumnInfo(name = "file_name")
    public final String fileName;

    @NonNull
    @ColumnInfo(name = "image_state")
    public final String imageState;

    @Nullable
    @ColumnInfo(name = "image_file_path")
    public final String imageFilePath;

    @Nullable
    @ColumnInfo(name = "image_error")
    public final String imageError;


    public CloudItemImageInfo(@NonNull String id,
                              @NonNull String name,
                              @NonNull String downloadLink,
                              @NonNull String fileName,
                              @NonNull String imageState,
                              @Nullable String imageFilePath,
                              @Nullable String imageError) {
        this.id = id;
        this.name = name;
        this.downloadLink = downloadLink;
        this.fileName = fileName;
        this.imageState = imageState;
        this.imageFilePath = imageFilePath;
        this.imageError = imageError;
    }

    @Override
    public String toString() {
        return "CloudItemImageInfo{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", imageState='" + imageState + '\'' +
                ", imageFilePath='" + imageFilePath + '\'' +
                ", imageError='" + imageError + '\'' +
                '}';
    }
}
