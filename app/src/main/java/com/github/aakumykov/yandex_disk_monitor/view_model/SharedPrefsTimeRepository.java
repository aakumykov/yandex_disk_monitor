package com.github.aakumykov.yandex_disk_monitor.view_model;

import android.content.SharedPreferences;

import com.github.aakumykov.yandex_disk_monitor.interfaces.TimeRepository;

import java.util.Date;

public class SharedPrefsTimeRepository implements TimeRepository {

    private static final String KEY_APP_TIME_OLD = "APP_TIME_OLD";
    private static final String KEY_APP_TIME_CURRENT = "APP_TIME_CURRENT";

    private static final String KEY_TAB_TIME_OLD = "TAB_TIME_OLD";
    private static final String KEY_TAB_TIME_CURRENT = "TAB_TIME_CURRENT";

    private final SharedPreferences mSharedPreferences;


    public SharedPrefsTimeRepository(SharedPreferences sharedPreferences) {
        mSharedPreferences = sharedPreferences;
    }


    @Override
    public void saveAppLaunchTime() {
        shiftStoredValues(KEY_APP_TIME_CURRENT, KEY_APP_TIME_OLD);
        saveNewValue(KEY_APP_TIME_CURRENT, currentTime());
    }

    @Override
    public void saveTabOpeningTime() {
        shiftStoredValues(KEY_TAB_TIME_CURRENT, KEY_TAB_TIME_OLD);
        saveNewValue(KEY_TAB_TIME_CURRENT, currentTime());
    }

    @Override
    public long getAppLastLaunchTime() {
        return mSharedPreferences.getLong(KEY_APP_TIME_OLD, currentTime());
    }

    @Override
    public long getTabLastOpeningTime() {
        return mSharedPreferences.getLong(KEY_TAB_TIME_OLD, currentTime());
    }


    private void shiftStoredValues(final String fromKey, final String toKey) {
        /* Здесь используется синхронный вызов "commit",
           чтобы вызов get-метода не успел отработать раньше. */
        mSharedPreferences.edit().putLong(
                toKey,
                mSharedPreferences.getLong(fromKey, currentTime())
        ).commit();
    }

    private void saveNewValue(String key, long value) {
        mSharedPreferences.edit().putLong(key, value).apply();
    }

    private long currentTime() {
        return new Date().getTime();
    }
}
