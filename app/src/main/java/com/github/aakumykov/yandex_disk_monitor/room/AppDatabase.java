package com.github.aakumykov.yandex_disk_monitor.room;

import androidx.room.Database;
import androidx.room.RoomDatabase;

import com.github.aakumykov.yandex_disk_monitor.room.entities.Item;

@Database(
        entities = { Item.class },
        version = 1
)
public abstract class AppDatabase extends RoomDatabase {

}
