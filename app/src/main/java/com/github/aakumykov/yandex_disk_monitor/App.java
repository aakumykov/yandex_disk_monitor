package com.github.aakumykov.yandex_disk_monitor;

import android.app.Application;

import androidx.room.Room;

import com.github.aakumykov.yandex_disk_monitor.room.AppDatabase;

public class App extends Application {

    private static AppDatabase sAppDatabase;

    @Override
    public void onCreate() {
        super.onCreate();

        sAppDatabase = Room
                .databaseBuilder(this, AppDatabase.class, "books")
                .fallbackToDestructiveMigration()
                .allowMainThreadQueries() // FIXME: убрать
                .build();
    }

    public static AppDatabase getAppDatabase() {
        return sAppDatabase;
    }
}
