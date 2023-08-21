package com.github.aakumykov.yandex_disk_monitor.utils.full_screen;

import androidx.annotation.Nullable;

public interface FullScreenToggler {

    void setFullScreenToggleCallback(@Nullable FullScreenToggleCallback callback);

    interface FullScreenToggleCallback {
        void onToggleFullScreenRequested();
    }
}
