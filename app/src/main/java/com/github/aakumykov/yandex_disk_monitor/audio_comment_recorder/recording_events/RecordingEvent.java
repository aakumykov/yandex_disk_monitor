package com.github.aakumykov.yandex_disk_monitor.audio_comment_recorder.recording_events;

import static com.github.aakumykov.argument_utils.ArgumentUtils.checkNotNull;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public abstract class RecordingEvent {

    public enum EventType {
        START,
        FINISH,
        ERROR,
        READY_TO_STOP,
        READY_TO_START
    }

    @NonNull
    private final CloudItem mCloudItem;


    public RecordingEvent(@NonNull CloudItem cloudItem) {
        mCloudItem = checkNotNull(cloudItem);
    }

    @NonNull
    public CloudItem getCloudItem() {
        return mCloudItem;
    }


    public static class Started extends RecordingEvent {
        public Started(@NonNull CloudItem cloudItem) {
            super(cloudItem);
        }
    }

    public static class Stopped extends RecordingEvent {
        public Stopped(@NonNull CloudItem cloudItem) {
            super(cloudItem);
        }
    }
}
