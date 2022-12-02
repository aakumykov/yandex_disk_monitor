package com.github.aakumykov.yandex_disk_monitor.image_state;

import com.github.aakumykov.yandex_disk_monitor.some_state.ErrorState;

public class ImageStateError extends ErrorState {

    public ImageStateError(Throwable error) {
        super(error);
    }
}
