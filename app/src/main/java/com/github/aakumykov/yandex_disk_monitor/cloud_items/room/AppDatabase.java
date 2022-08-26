package com.github.aakumykov.yandex_disk_monitor.cloud_items.room;

import androidx.room.Database;
import androidx.room.RoomDatabase;

import com.github.aakumykov.yandex_disk_monitor.cloud_items.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.cloud_items.room.dao.CloudItemsDAO;

@Database(
        entities = { CloudItem.class },
        version = 3
)
public abstract class AppDatabase extends RoomDatabase {

    public abstract CloudItemsDAO getCloudItemsDAO();
}
