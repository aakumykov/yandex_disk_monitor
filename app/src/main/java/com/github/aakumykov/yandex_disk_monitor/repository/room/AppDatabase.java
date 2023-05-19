package com.github.aakumykov.yandex_disk_monitor.repository.room;

import androidx.room.Database;
import androidx.room.RoomDatabase;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.SoundFileStateDAO;

@Database(
        entities = { CloudItem.class },
        version = 37
)
public abstract class AppDatabase extends RoomDatabase {

    public abstract CloudItemsDAO getCloudItemsDAO();

    public abstract AllItemsDAO getAllItemsDAO();

    public abstract CloudItemRecorderDAO getCloutItemRecorderDAO();

    public abstract SoundFileStateDAO getSoundFileStateDAO();

    public abstract CloudItemResettingDAO getCloudItemResettingDAO();
}
