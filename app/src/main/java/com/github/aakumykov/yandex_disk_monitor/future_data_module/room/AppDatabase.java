package com.github.aakumykov.yandex_disk_monitor.future_data_module.room;

import androidx.room.Database;
import androidx.room.RoomDatabase;

import com.github.aakumykov.yandex_disk_monitor.future_data_module.model.CloudItem;

@Database(
        entities = { CloudItem.class },
        version = 17
)
public abstract class AppDatabase extends RoomDatabase {

    public abstract CloudItemsDAO getCloudItemsDAO();
}
