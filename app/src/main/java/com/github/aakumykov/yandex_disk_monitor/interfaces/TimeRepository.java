package com.github.aakumykov.yandex_disk_monitor.interfaces;

public interface TimeRepository {
    void saveAppLaunchTime();

    void saveTabOpeningTime();

    long getAppLastLaunchTime();

    long getTabLastOpeningTime();
}
