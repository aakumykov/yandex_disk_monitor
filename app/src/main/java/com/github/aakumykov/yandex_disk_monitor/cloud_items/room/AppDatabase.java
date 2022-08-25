package com.github.aakumykov.yandex_disk_monitor.cloud_items.room;

import androidx.room.Database;
import androidx.room.RoomDatabase;

import com.github.aakumykov.yandex_disk_monitor.cloud_items.room.entities.CloudItem;

@Database(
        entities = { CloudItem.class },
        version = 1
)
public abstract class AppDatabase extends RoomDatabase {

    public abstract CloudItemsDAO getCloudItemsDAO();
}
