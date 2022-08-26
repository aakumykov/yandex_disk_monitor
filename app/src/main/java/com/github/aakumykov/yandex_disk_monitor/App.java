package com.github.aakumykov.yandex_disk_monitor;

import android.app.Application;

import androidx.room.Room;

import com.github.aakumykov.yandex_disk_monitor.cloud_items.room.AppDatabase;

public class App extends Application {

    private static AppDatabase sAppDatabase;

    @Override
    public void onCreate() {
        super.onCreate();
        sAppDatabase = Room
                .databaseBuilder(this, AppDatabase.class, "books")
                .fallbackToDestructiveMigration()
                .allowMainThreadQueries()
                .build();
    }

    public static AppDatabase getAppDatabase() {
        return sAppDatabase;
    }
}
