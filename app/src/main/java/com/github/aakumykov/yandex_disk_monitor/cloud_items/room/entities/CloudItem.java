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
    public final String fileName;

    @NonNull
    public final String remoteURL;

    @Nullable
    public String previewURL;

    public final long cTime;


    public CloudItem(@NonNull String id,
                     @NonNull String fileName,
                     @NonNull String remoteURL,
                     @Nullable String previewURL,
                     long cTime
    ) {
        this.id = id;
        this.fileName = fileName;
        this.remoteURL = remoteURL;
        this.previewURL = previewURL;
        this.cTime = cTime;
    }


}
