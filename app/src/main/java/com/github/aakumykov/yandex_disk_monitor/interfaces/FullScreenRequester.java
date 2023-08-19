package com.github.aakumykov.yandex_disk_monitor.interfaces;

import androidx.lifecycle.LiveData;

public interface FullScreenRequester {
    LiveData<Boolean> getIsFullScreenLiveData();
}
