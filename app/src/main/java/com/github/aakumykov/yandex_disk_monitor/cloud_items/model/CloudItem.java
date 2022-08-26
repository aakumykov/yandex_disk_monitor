package com.github.aakumykov.yandex_disk_monitor.cloud_items.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "cloud_items")
public class CloudItem {

    @PrimaryKey @NonNull
    public final String id;

    @NonNull
    public final String name;

    @Nullable
    public final String remoteURL;

    @Nullable
    public String previewURL;

    public final long cTime;
    public final long mTime;

    public final boolean isDir;

    public CloudItem(@NonNull String id,
                     @NonNull String name,
                     boolean isDir,
                     @Nullable String remoteURL,
                     @Nullable String previewURL,
                     long cTime,
                     long mTime
    ) {
        this.id = id;
        this.name = name;
        this.isDir = isDir;
        this.remoteURL = remoteURL;
        this.previewURL = previewURL;
        this.cTime = cTime;
        this.mTime = mTime;
    }

    @NonNull @Override
    public String toString() {
        return CloudItem.class.getSimpleName() + " { (" + (isDir?"dir":"file") + ") " + name + " }";
    }
}
