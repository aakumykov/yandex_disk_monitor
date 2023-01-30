package com.github.aakumykov.yandex_disk_monitor.repository.room;

import androidx.room.Database;
import androidx.room.RoomDatabase;

import com.github.aakumykov.yandex_disk_monitor.SoundStateDAO;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

@Database(
        entities = { CloudItem.class },
        version = 34
)
public abstract class AppDatabase extends RoomDatabase {

    public abstract CloudItemsDAO getCloudItemsDAO();

    public abstract AllItemsDAO getAllItemsDAO();

    public abstract CloudItemRecorderDAO getCloutItemRecorderDAO();

    public abstract SoundStateDAO getSoundStateDAO();

    public abstract DownloadLinkDAO getDownloadLinkDAO();

    public abstract ImageInfoDAO getImageInfoDAO();
}
