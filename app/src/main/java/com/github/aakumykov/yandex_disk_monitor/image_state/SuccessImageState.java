package com.github.aakumykov.yandex_disk_monitor.image_state;

import com.github.aakumykov.yandex_disk_monitor.some_state.SuccessState;

public class SuccessImageState extends SuccessState {

    private final String mId;
    private final String mFileName;
    private final String mFilePath;

    public SuccessImageState(String id,
                             String fileName,
                             String filePath) {
        mId = id;
        mFileName = fileName;
        mFilePath = filePath;
    }

    public String getId() {
        return mId;
    }

    public String getFileName() {
        return mFileName;
    }

    public String getFilePath() {
        return mFilePath;
    }
}
