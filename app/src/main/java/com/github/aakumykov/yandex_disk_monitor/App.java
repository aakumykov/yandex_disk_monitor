package com.github.aakumykov.yandex_disk_monitor;

import android.app.Application;
import android.content.Context;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.preference.PreferenceManager;
import androidx.room.Room;

import com.github.aakumykov.yandex_disk_monitor.config.CacheConfig;
import com.github.aakumykov.yandex_disk_monitor.config.DbConfig;
import com.github.aakumykov.yandex_disk_monitor.interfaces.TimeRepository;
import com.github.aakumykov.yandex_disk_monitor.repository.room.AppDatabase;
import com.github.aakumykov.yandex_disk_monitor.settings_publisher.AgeSettingsProvider;
import com.github.aakumykov.yandex_disk_monitor.settings_publisher.SettingsPublisher;
import com.github.aakumykov.yandex_disk_monitor.view_model.SharedPrefsTimeRepository;

import java.io.File;

public class App extends Application {

    private static final String SHARED_PREFS_NAME = "app_preferences";
    private static final String KEY_OLD_LAUNCH_TIME = "OLD_LAUNCH_TIME";
    private static final String KEY_CURRENT_LAUNCH_TIME = "NEW_LAUNCH_TIME";
    private static AppDatabase sAppDatabase;

    @Override
    public void onCreate() {
        super.onCreate();
        prepareRoom(this);
        prepareCacheDirs();
        saveLaunchTime();
        prepareSettingsPublisher();
    }


    private static void prepareRoom(@NonNull Context applicationContext) {
        sAppDatabase = Room
                .databaseBuilder(applicationContext, AppDatabase.class, DbConfig.DB_NAME)
                .fallbackToDestructiveMigration()
                .allowMainThreadQueries() // FIXME: убрать
                .build();
    }

    private void prepareCacheDirs() {
        createCacheDirIfNotExists(CacheConfig.PREVIEW_DIR_NAME);
        createCacheDirIfNotExists(CacheConfig.IMAGE_DIR_NAME);
    }

    @Deprecated
    private void saveLaunchTime() {

        final TimeRepository timeRepository = SharedPrefsTimeRepository.getInstance(this);
        timeRepository.saveAppLaunchTime();

        /*final SharedPreferences sp = getSharedPreferences(SHARED_PREFS_NAME, MODE_PRIVATE);

        final long previousLaunchTime = sp.getLong(KEY_CURRENT_LAUNCH_TIME, 0L);
        final long currentTime = new Date().getTime();

        sp.edit().putLong(KEY_OLD_LAUNCH_TIME, previousLaunchTime).apply();
        sp.edit().putLong(KEY_CURRENT_LAUNCH_TIME, currentTime).apply();*/
    }

    private void createCacheDirIfNotExists(String dirName) {
        File dir = new File(getCacheDir(), dirName);
        if (!dir.exists())
            if (!dir.mkdir())
                Toast.makeText(this,
                        getString(R.string.APP_cannot_create_cache_dir, dirName),
                        Toast.LENGTH_SHORT).show();
    }

    private void prepareSettingsPublisher() {
        SettingsPublisher settingsPublisher = SettingsPublisher.getInstance();
        settingsPublisher.addProvider(AgeSettingsProvider.TAG, new AgeSettingsProvider(this.getResources()));

        PreferenceManager.getDefaultSharedPreferences(this)
                .registerOnSharedPreferenceChangeListener(settingsPublisher::processPreferencesChange);
    }


    public static synchronized AppDatabase getAppDatabase(@NonNull Context context) {
        if (null == sAppDatabase)
            prepareRoom(context);
        return sAppDatabase;
    }

    @Deprecated
    public static long getLastLaunchTime(@NonNull Context context) {
        return context.getSharedPreferences(SHARED_PREFS_NAME, Context.MODE_PRIVATE)
                .getLong(KEY_OLD_LAUNCH_TIME, 0L);
    }
}
