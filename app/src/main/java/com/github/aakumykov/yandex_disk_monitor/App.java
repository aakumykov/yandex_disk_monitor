package com.github.aakumykov.yandex_disk_monitor;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.room.Room;

import com.github.aakumykov.yandex_disk_monitor.config.CacheConfig;
import com.github.aakumykov.yandex_disk_monitor.config.DbConfig;
import com.github.aakumykov.yandex_disk_monitor.future_data_module.room.AppDatabase;

import java.io.File;
import java.util.Date;

public class App extends Application {

    private static final String SHARED_PREFS_NAME = "app_preferences";
    private static final String KEY_LAST_LAUNCH_TIME = "LAST_LAUNCH_TIME";
    private static AppDatabase sAppDatabase;

    @Override
    public void onCreate() {
        super.onCreate();
        prepareRoom();
        prepareCacheDirs();
        saveLaunchTime();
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

    private void saveLaunchTime() {
        final SharedPreferences sp = getSharedPreferences(SHARED_PREFS_NAME, MODE_PRIVATE);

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


    public static long getLastLaunchTime(@NonNull Context context) {
        return shredPrefs(context).getLong(KEY_LAST_LAUNCH_TIME, 0L);
    }

    private void saveNewLaunchTime() {
        shredPrefs().edit()
                .putLong(KEY_LAST_LAUNCH_TIME, new Date().getTime())
                .apply();
    }

    private static SharedPreferences shredPrefs(@NonNull Context context) {
        return context.getSharedPreferences(SHARED_PREFS_NAME, Context.MODE_PRIVATE);
    }
}
