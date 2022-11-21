package com.github.aakumykov.yandex_disk_monitor.audio_comment_recorder.recording_events;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public class RecordingErrorEvent extends RecordingEvent {

    @NonNull
    private final Throwable mError;

    public RecordingErrorEvent(@NonNull CloudItem cloudItem, @NonNull Throwable t) {
        super(EventType.ERROR, cloudItem);
        mError = t;
    }

    @NonNull
    public Throwable getError() {
        return mError;
    }
}
