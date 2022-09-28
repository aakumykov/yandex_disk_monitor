package com.github.aakumykov.yandex_disk_monitor.interfaces;

import androidx.lifecycle.LiveData;

public interface TitlePublisher {
    LiveData<String> getTitleLiveData();
}
