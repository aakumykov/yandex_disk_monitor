package com.github.aakumykov.yandex_disk_monitor.view_model.main;

public interface AppPreferences {

    boolean getUpdatesCheckEnabled();
    long getUpdatesCheckInterval();
    long getNewItemsMaxAge();
}
