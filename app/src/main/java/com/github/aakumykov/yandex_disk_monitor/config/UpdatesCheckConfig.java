package com.github.aakumykov.yandex_disk_monitor.config;

import androidx.annotation.StringRes;

import com.github.aakumykov.yandex_disk_monitor.R;

public class UpdatesCheckConfig {
    private UpdatesCheckConfig() {}

    public static final boolean DEFAULT_UPDATES_CHECK_ENABLED = true;
    public static final int DEFAULT_UPDATES_CHECK_INTERVAL_MINUTES = 60;
    @StringRes
    public static final int DEFAULT_NEW_ITEMS_MAX_AGE = R.string.default_new_items_max_age;
}
