package com.github.aakumykov.yandex_disk_monitor.repository.room;

import androidx.room.AutoMigration;
import androidx.room.Database;
import androidx.room.RoomDatabase;

import com.github.aakumykov.yandex_disk_monitor.SoundFileStateDAO;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

@Database(
        entities = { CloudItem.class },
        exportSchema = true,
        version = 39,
        autoMigrations = {
                @AutoMigration(from = 37, to = 38),
                @AutoMigration(from = 38, to = 39)
        }
)
public abstract class AppDatabase extends RoomDatabase {

    public abstract CloudItemsDAO getCloudItemsDAO();

    public abstract AllItemsDAO getAllItemsDAO();

    public abstract CloudItemRecorderDAO getCloutItemRecorderDAO();

    public abstract SoundFileStateDAO getSoundFileStateDAO();

    public abstract CloudItemResettingDAO getCloudItemResettingDAO();

    public abstract CloudItemProbeBrakesDAO getCloudItemProbeBrakesDAO();

    public abstract CloudItemErrorSettingDAO getCloudItemErrorWritingDAO();
}
