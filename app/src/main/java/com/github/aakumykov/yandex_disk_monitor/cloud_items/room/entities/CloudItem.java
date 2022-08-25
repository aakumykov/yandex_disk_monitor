package com.github.aakumykov.yandex_disk_monitor.cloud_items.room.entities;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "cloud_items")
public class CloudItem {

    @PrimaryKey @NonNull
    public final String id;

    @NonNull
    public final String title;

    @Nullable
    public final String remoteURL;

    @Nullable
    public String previewURL;

    public final long cTime;

    public final boolean isDir;

    public CloudItem(@NonNull String id,
                     @NonNull String title,
                     boolean isDir,
                     @Nullable String remoteURL,
                     @Nullable String previewURL,
                     long cTime
    ) {
        this.id = id;
        this.title = title;
        this.isDir = isDir;
        this.remoteURL = remoteURL;
        this.previewURL = previewURL;
        this.cTime = cTime;
    }

    @NonNull @Override
    public String toString() {
        return CloudItem.class.getSimpleName() + " { (" + (isDir?"dir":"file") + ") " + title + " }";
    }
}
