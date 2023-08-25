package com.github.aakumykov.yandex_disk_monitor.utils.full_screen;

import androidx.annotation.Nullable;

public interface FitScreenToggler {

    // FIXME: путано!
    // TODO: нужны коллбеки зашёл/вышел

    void setFitScreenToggleCallback(@Nullable FitScreenToggleCallback callback);

    interface FitScreenToggleCallback {
        void onToggleFitScreenRequested();
    }
}
