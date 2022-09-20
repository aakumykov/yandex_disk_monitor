package com.github.aakumykov.yandex_disk_monitor;

import android.app.Application;
import android.widget.Toast;

import androidx.room.Room;

import com.github.aakumykov.yandex_disk_monitor.config.CacheConfig;
import com.github.aakumykov.yandex_disk_monitor.config.DbConfig;
import com.github.aakumykov.yandex_disk_monitor.future_data_module.room.AppDatabase;

import java.io.File;

public class App extends Application {

    private static AppDatabase sAppDatabase;

    @Override
    public void onCreate() {
        super.onCreate();
        prepareRoom();
        prepareCacheDirs();
    }

    private void prepareRoom() {
        sAppDatabase = Room
                .databaseBuilder(this, AppDatabase.class, DbConfig.DB_NAME)
                .fallbackToDestructiveMigration()
                .allowMainThreadQueries() // FIXME: убрать
                .build();
    }

    private void prepareCacheDirs() {
        createCacheDirIfNotExists(CacheConfig.PREVIEW_DIR_NAME);
        createCacheDirIfNotExists(CacheConfig.IMAGE_DIR_NAME);
    }

    private void createCacheDirIfNotExists(String dirName) {
        File dir = new File(getCacheDir(), dirName);
        if (!dir.exists())
            if (!dir.mkdir())
                Toast.makeText(this,
                        getString(R.string.APP_cannot_create_cache_dir, dirName),
                        Toast.LENGTH_SHORT).show();
    }

    public static AppDatabase getAppDatabase() {
        return sAppDatabase;
    }
}
