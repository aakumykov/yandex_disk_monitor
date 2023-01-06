package com.github.aakumykov.yandex_disk_monitor.interfaces;

import com.github.aakumykov.yandex_disk_monitor.other.SingleLiveEvent;

public interface ScreenOrientationLockRequester {

    SingleLiveEvent<Boolean> getScreenOrientationLockedRequest();
    void requestScreenOrientationLock(Boolean isLocked);
}
