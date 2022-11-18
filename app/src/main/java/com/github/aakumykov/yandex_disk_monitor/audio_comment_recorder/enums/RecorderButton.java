package com.github.aakumykov.yandex_disk_monitor.audio_comment_recorder.enums;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public abstract class RecorderButton {

    @NonNull private final Mode mMode;
    @NonNull private final CloudItem mCloudItem;


    protected RecorderButton(@NonNull Mode mode, @NonNull CloudItem cloudItem) {
        mMode = mode;
        mCloudItem = cloudItem;
    }

    @NonNull
    public Mode getMode() {
        return mMode;
    }

    @NonNull
    public CloudItem getCloudItem() {
        return mCloudItem;
    }



    public static class RecorderButtonStartStop extends RecorderButton {
        public RecorderButtonStartStop(@NonNull CloudItem cloudItem) {
            super(Mode.START_STOP, cloudItem);
        }
    }


    public enum Mode {
        START_STOP
    }
}
