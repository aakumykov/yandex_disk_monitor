package com.github.aakumykov.yandex_disk_monitor.interfaces;

public interface TimeRepository {
    void saveAppLastLaunchTime(long time);

    void saveTabLastOpeningTime(long time);

    long getAppLastLaunchTime();

    long getTabLastOpeningTime();
}
