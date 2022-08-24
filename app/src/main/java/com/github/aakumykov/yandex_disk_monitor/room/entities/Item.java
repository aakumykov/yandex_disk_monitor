package com.github.aakumykov.yandex_disk_monitor.room.entities;

import androidx.room.Entity;

@Entity(tableName = "items")
public class Item {

    private final String id;
    private final String fileName;
    private final String remoteURL;
    private final long cTime;

    public Item(String id, String fileName, String remoteURL, long cTime) {
        this.id = id;
        this.fileName = fileName;
        this.remoteURL = remoteURL;
        this.cTime = cTime;
    }
}
