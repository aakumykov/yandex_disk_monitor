package com.github.aakumykov.yandex_disk_monitor.update_check_settings;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.github.aakumykov.yandex_disk_monitor.R;

public class CurrentUpdateCheckSettings extends UpdateCheckSettings {

    private final boolean mIsEnabled;
    private final long mInterval;
    private final static String PREFIX = "current_";

    public CurrentUpdateCheckSettings(@NonNull Context context,  @NonNull SharedPreferences sharedPreferences) {

        mIsEnabled = sharedPreferences.getBoolean(PREFIX+"check_for_updates", true);

        final int defaultInterval = context.getResources().getInteger(R.integer.default_updates_check_interval);
        mInterval = sharedPreferences.getInt(PREFIX+"updates_check_interval", defaultInterval);
    }

    @Override
    public boolean isEnabled() {
        return mIsEnabled;
    }

    @Override
    public long getInterval() {
        return mInterval;
    }

    @Override
    public boolean equals(@Nullable Object obj) {
        return super.equals(obj);
    }
}
