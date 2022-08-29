package com.github.aakumykov.yandex_disk_monitor.cloud_items.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "cloud_items")
public class CloudItem {

    @PrimaryKey @NonNull
    public final String name;

    @Nullable
    public final String downloadURL;

    @Nullable
    public String previewURL;

    public final long cTime;
    public final long mTime;

    public final boolean isDir;

    public CloudItem(@NonNull String name,
                     boolean isDir,
                     @Nullable String downloadURL,
                     @Nullable String previewURL,
                     long cTime,
                     long mTime
    ) {
        this.name = name;
        this.isDir = isDir;
        this.downloadURL = downloadURL;
        this.previewURL = previewURL;
        this.cTime = cTime;
        this.mTime = mTime;
    }

    @NonNull @Override
    public String toString() {
        return CloudItem.class.getSimpleName() + " { (" + (isDir?"dir":"file") + ") " + name + " }";
    }
}
