package com.github.aakumykov.yandex_disk_monitor.cloud_items.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "cloud_items")
public class CloudItem {

    @PrimaryKey @NonNull
    public final String name;

    @NonNull
    public final String resourceKey;

    @Nullable
    public final String path;

    @Nullable
    public final String downloadURL;

    @Nullable
    public String previewURL;

    public final long cTime;
    public final long mTime;

    public final boolean isDir;

    public final String errorMessage;

    public CloudItem(@NonNull String name,
                     @NonNull String resourceKey, @Nullable String path, boolean isDir,
                     @Nullable String downloadURL,
                     @Nullable String previewURL,
                     long cTime,
                     long mTime,
                     @Nullable String errorMessage) {
        this.name = name;
        this.resourceKey = resourceKey;
        this.path = path;
        this.isDir = isDir;
        this.downloadURL = downloadURL;
        this.previewURL = previewURL;
        this.cTime = cTime;
        this.mTime = mTime;
        this.errorMessage = errorMessage;
    }

    @NonNull @Override
    public String toString() {
        return CloudItem.class.getSimpleName() + " { (" + (isDir?"dir":"file") + ") " + name + " }";
    }
}
