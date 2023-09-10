package com.github.aakumykov.yandex_disk_monitor.interfaces;

import com.github.aakumykov.full_screen_helper.FullScreenState;

public interface FullScreenStateConsumer {
    void onNewFullScreenState(FullScreenState fullScreenState);
}
