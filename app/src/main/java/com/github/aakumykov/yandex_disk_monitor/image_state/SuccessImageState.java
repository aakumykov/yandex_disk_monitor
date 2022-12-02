package com.github.aakumykov.yandex_disk_monitor.image_state;

import com.github.aakumykov.yandex_disk_monitor.some_state.SuccessState;

public class SuccessImageState extends SuccessState {

    private final String mFilePath;

    public SuccessImageState(String filePath) {
        this.mFilePath = filePath;
    }

    public String getFilePath() {
        return mFilePath;
    }
}
