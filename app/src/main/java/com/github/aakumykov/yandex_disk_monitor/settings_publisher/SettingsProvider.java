package com.github.aakumykov.yandex_disk_monitor.settings_publisher;

import android.content.SharedPreferences;
import android.content.res.Resources;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;

public abstract class SettingsProvider<T extends SettingEntity> {

    public SettingsProvider(@NonNull Resources resources) {

    }

    public abstract LiveData<T> getLiveData();

    public abstract boolean isConsumes(final String changedKey);

    public abstract void update(final SharedPreferences sharedPreferences, final String changedKey);
}
