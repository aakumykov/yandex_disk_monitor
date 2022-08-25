package com.github.aakumykov.yandex_disk_monitor.cloud_items.room.entities;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "items")
public class CloudItem {

    @PrimaryKey @NonNull
    public final String id;

    @NonNull
    public final String title;

    @NonNull
    public final String remoteURL;

    @Nullable
    public String previewURL;

    public final long cTime;


    public CloudItem(@NonNull String id,
                     @NonNull String title,
                     @NonNull String remoteURL,
                     @Nullable String previewURL,
                     long cTime
    ) {
        this.id = id;
        this.title = title;
        this.remoteURL = remoteURL;
        this.previewURL = previewURL;
        this.cTime = cTime;
    }


}
