package com.github.aakumykov.yandex_disk_monitor.audio_comment_recorder.recording_events;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public class RecordingStartedEvent extends RecordingEvent {

    public RecordingStartedEvent(@NonNull CloudItem cloudItem) {
        super(EventType.START, cloudItem);
    }
}
