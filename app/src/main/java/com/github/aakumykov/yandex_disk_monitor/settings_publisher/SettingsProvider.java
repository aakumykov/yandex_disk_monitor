package com.github.aakumykov.yandex_disk_monitor.settings_publisher;

import android.content.SharedPreferences;
import android.content.res.Resources;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.lifecycle.LiveData;

public abstract class SettingsProvider<T extends SettingsEntity> {

    private final Resources mResources;

    public SettingsProvider(@NonNull Resources resources) {
        mResources = resources;
    }


    public abstract LiveData<T> getLiveData();

    public abstract boolean isConsumes(final String changedKey);

    public abstract void update(final SharedPreferences sharedPreferences, final String changedKey);


    protected String string(@StringRes int strRes) {
        return mResources.getString(strRes);
    }
}
