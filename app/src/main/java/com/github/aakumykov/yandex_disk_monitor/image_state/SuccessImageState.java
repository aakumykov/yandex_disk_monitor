package com.github.aakumykov.yandex_disk_monitor.image_state;

import com.github.aakumykov.yandex_disk_monitor.some_state.SuccessState;

public class SuccessImageState extends SuccessState {

    private final String fileName;
    private final String mFilePath;

    public SuccessImageState(String fileName,
                             String filePath) {
        this.fileName = fileName;
        this.mFilePath = filePath;
    }

    public String getFileName() {
        return fileName;
    }

    public String getFilePath() {
        return mFilePath;
    }
}
