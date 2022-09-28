package com.github.aakumykov.yandex_disk_monitor.interfaces;

import androidx.lifecycle.LiveData;

import com.github.aakumykov.yandex_disk_monitor.other.CustomMenuAction;

public interface MenuPublisher {
    LiveData<CustomMenuAction[]> getMenuLiveData();
}
