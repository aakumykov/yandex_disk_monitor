package com.github.aakumykov.yandex_disk_monitor.update_check_settings;

import android.content.SharedPreferences;

import androidx.annotation.NonNull;

public class NewUpdateCheckSettings extends UpdateCheckSettings {

    public NewUpdateCheckSettings(@NonNull SharedPreferences sharedPreferences) {
        super();
    }

    @Override
    public boolean isEnabled() {
        return false;
    }

    @Override
    public long getInterval() {
        return 0;
    }
}
