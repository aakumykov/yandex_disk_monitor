package com.github.aakumykov.yandex_disk_monitor.repository.time;

import static android.content.Context.MODE_PRIVATE;

import android.content.Context;
import android.content.SharedPreferences;

import com.github.aakumykov.yandex_disk_monitor.config.TimeStorageConfig;
import com.github.aakumykov.yandex_disk_monitor.interfaces.TimeRepository;

import java.util.Date;

public class SharedPrefsTimeRepository implements TimeRepository {

    private static final int DEFAULT_VALUE = -1;
    private static final String KEY_NEW_ITEMS_SEEING_TIME = "NEW_ITEMS_SEEING_TIME";
    private static final String KEY_OLD_APP_LAUNCH_TIME = "OLD_APP_LAUNCH_TIME";
    private static final String KEY_CURRENT_APP_LAUNCH_TIME = "CURRENT_APP_LAUNCH_TIME";
    private static SharedPrefsTimeRepository sOurInstance;
    private final SharedPreferences mSharedPreferences;


    public static synchronized TimeRepository getInstance(Context context) {
        if (null == sOurInstance)
            sOurInstance = new SharedPrefsTimeRepository(
                    context.getSharedPreferences(TimeStorageConfig.TIME_PREFS_NAME, MODE_PRIVATE));
        return sOurInstance;
    }

    private SharedPrefsTimeRepository(SharedPreferences sharedPreferences) {
        mSharedPreferences = sharedPreferences;
    }


    // Новые методы
    @Override
    public void saveAppLaunchTime() {
        shiftOldAppLaunchTime();
        saveNewAppLaunchTime();
    }

    private void shiftOldAppLaunchTime() {
        /* Вызов commit(), а не apply() нужен для того,
           чтобы старое значение успело переместиться
           перед записью нового.*/
        mSharedPreferences.edit().putLong(
                KEY_OLD_APP_LAUNCH_TIME,
                mSharedPreferences.getLong(KEY_CURRENT_APP_LAUNCH_TIME, DEFAULT_VALUE)
            ).commit();
    }

    private void saveNewAppLaunchTime() {
        mSharedPreferences.edit()
                .putLong(KEY_CURRENT_APP_LAUNCH_TIME, currentTime())
                .apply();
    }

    @Override
    public void saveNewItemsSeeingTime() {
        mSharedPreferences.edit()
                .putLong(KEY_NEW_ITEMS_SEEING_TIME, currentTime())
                .apply();
    }

    @Override
    public long getNewItemsSeeingTime() {
        return mSharedPreferences.getLong(KEY_NEW_ITEMS_SEEING_TIME, DEFAULT_VALUE);
    }

    @Override
    public long getOldAppLaunchTime() {
        return mSharedPreferences.getLong(KEY_OLD_APP_LAUNCH_TIME, DEFAULT_VALUE);
    }


    private long currentTime() {
        return new Date().getTime();
    }
}
