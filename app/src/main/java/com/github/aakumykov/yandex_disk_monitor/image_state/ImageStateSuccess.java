package com.github.aakumykov.yandex_disk_monitor.image_state;

import com.github.aakumykov.yandex_disk_monitor.some_state.SuccessState;

public class ImageStateSuccess extends SuccessState {

    private final String mFilePath;

    public ImageStateSuccess(String filePath) {
        this.mFilePath = filePath;
    }

    public String getFilePath() {
        return mFilePath;
    }
}
