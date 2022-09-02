package com.github.aakumykov.yandex_disk_monitor.room;

import androidx.room.Database;
import androidx.room.RoomDatabase;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.room.dao.CloudItemsDAO;

@Database(
        entities = { CloudItem.class },
        version = 13
)
public abstract class AppDatabase extends RoomDatabase {

    public abstract CloudItemsDAO getCloudItemsDAO();
}
