package com.github.aakumykov.yandex_disk_monitor.recorder.audio_comment_recorder.recording_events;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public class RecordingErrorEvent extends RecordingEvent {

    @NonNull
    private final Exception mError;

    public RecordingErrorEvent(@NonNull CloudItem cloudItem, @NonNull Exception e) {
        super(cloudItem);
        mError = e;
    }

    @NonNull
    public Exception getError() {
        return mError;
    }
}
