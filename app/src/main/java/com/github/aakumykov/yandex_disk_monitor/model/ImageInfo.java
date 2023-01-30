package com.github.aakumykov.yandex_disk_monitor.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.ColumnInfo;

import com.github.aakumykov.yandex_disk_monitor.enums.OpState;

public class ImageInfo {

    @NonNull
    public final String name;

    @NonNull
    public final String id;

    @Nullable
    @ColumnInfo(name = "download_link")
    public final String downloadLink;

    @NonNull
    @ColumnInfo(name = "file_name")
    public final String fileName;

    @NonNull
    @ColumnInfo(name = "image_state")
    public final OpState state;

    @Nullable
    @ColumnInfo(name = "image_file_path")
    public final String imageFilePath;

    @Nullable
    @ColumnInfo(name = "image_error")
    public final String imageError;

    @ColumnInfo(name = "image_error_count")
    public final int imageErrorCount;


    public ImageInfo(@NonNull String name,
                     @NonNull String id,
                     @NonNull String fileName,
                     @Nullable String downloadLink,
                     @NonNull OpState state,
                     @Nullable String imageFilePath,
                     @Nullable String imageError,
                     int imageErrorCount) {
        this.id = id;
        this.name = name;
        this.downloadLink = downloadLink;
        this.fileName = fileName;
        this.state = state;
        this.imageFilePath = imageFilePath;
        this.imageError = imageError;
        this.imageErrorCount = imageErrorCount;
    }

    @Override @NonNull
    public String toString() {
        return "ImageInfo{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", imageState='" + state + '\'' +
                ", imageFilePath='" + imageFilePath + '\'' +
                ", imageError='" + imageError + '\'' +
                '}';
    }
}
