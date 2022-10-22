package com.github.aakumykov.yandex_disk_monitor.view_model.main;

import androidx.annotation.Nullable;

public interface AppPreferences {

    boolean getUpdatesCheckEnabled();
    long getUpdatesCheckInterval();
    long getNewItemsMaxAge();
    @Nullable String getResourceKey();
}
