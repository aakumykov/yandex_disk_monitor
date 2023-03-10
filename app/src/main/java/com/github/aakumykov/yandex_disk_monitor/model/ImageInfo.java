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

    @NonNull
    @ColumnInfo(name = "file_name")
    public final String fileName;

    @NonNull
    @ColumnInfo(name = "image_state")
    public final OpState imageState;

    @Nullable
    @ColumnInfo(name = "image_file_path")
    public final String imageFilePath;

    @Nullable
    @ColumnInfo(name = "image_error")
    public final String imageError;

    @ColumnInfo(name = "image_error_count")
    public final int imageErrorCount;

    @Nullable
    @ColumnInfo(name = "download_link")
    public String downloadLink;


    public ImageInfo(@NonNull String name,
                     @NonNull String id,
                     @NonNull String fileName,
                     @NonNull OpState imageState,
                     @Nullable String imageFilePath,
                     @Nullable String imageError,
                     int imageErrorCount,
                     @Nullable String downloadLink) {
        this.id = id;
        this.name = name;
        this.fileName = fileName;
        this.imageState = imageState;
        this.imageFilePath = imageFilePath;
        this.imageError = imageError;
        this.imageErrorCount = imageErrorCount;
        this.downloadLink = downloadLink;
    }

    @Override
    public String toString() {
        return "ImageInfo{" +
                "name='" + name + '\'' +
                ", id='" + id + '\'' +
                ", fileName='" + fileName + '\'' +
                ", imageState=" + imageState +
                ", imageFilePath='" + imageFilePath + '\'' +
                ", imageError='" + imageError + '\'' +
                ", imageErrorCount=" + imageErrorCount +
                ", downloadLink='" + downloadLink + '\'' +
                '}';
    }
}
