package com.github.aakumykov.yandex_disk_monitor.interfaces;

// TODO: переименовать
public interface TimeRepository {

    void saveAppLaunchTime();
    void saveNewItemsSeeingTime();

    long getOldAppLaunchTime();
    long getNewItemsSeeingTime();
}
