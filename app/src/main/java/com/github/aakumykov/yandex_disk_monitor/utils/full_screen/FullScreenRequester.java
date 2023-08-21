package com.github.aakumykov.yandex_disk_monitor.utils.full_screen;

import androidx.lifecycle.LiveData;

public interface FullScreenRequester {
    LiveData<Boolean> getIsFullScreenLiveData();
}
