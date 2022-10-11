package com.github.aakumykov.yandex_disk_monitor.view_model;

import android.content.SharedPreferences;

import com.github.aakumykov.yandex_disk_monitor.interfaces.TimeRepository;

import java.util.Date;

public class SharedPrefsTimeRepository implements TimeRepository {

    private static final String KEY_APP_TIME = "APP_TIME";
    private static final String KEY_TAB_TIME = "TAB_TIME";

    private final SharedPreferences mSharedPreferences;

    public SharedPrefsTimeRepository(SharedPreferences sharedPreferences) {
        mSharedPreferences = sharedPreferences;
    }


    @Override
    public void saveAppLastLaunchTime(long time) {
        mSharedPreferences.edit().putLong(KEY_APP_TIME, time).apply();
    }

    @Override
    public void saveTabLastOpeningTime(long time) {
        mSharedPreferences.edit().putLong(KEY_TAB_TIME, time).apply();
    }

    @Override
    public long getAppLastLaunchTime() {
        return mSharedPreferences.getLong(KEY_APP_TIME, currentTime());
    }

    @Override
    public long getTabLastOpeningTime() {
        return mSharedPreferences.getLong(KEY_TAB_TIME, currentTime());
    }


    private long currentTime() {
        return new Date().getTime();
    }
}
