package com.github.aakumykov.yandex_disk_monitor.audio_comment_recorder.recording_events;

import static com.github.aakumykov.argument_utils.ArgumentUtils.checkNotNull;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public abstract class RecordingEvent {

    public enum EventType {
        START,
        FINISH,
        ERROR
    }

    @NonNull
    private final EventType mEventType;

    @NonNull
    private final CloudItem mCloudItem;


    public RecordingEvent(@NonNull EventType eventType, @NonNull CloudItem cloudItem) {
        mEventType = eventType;
        mCloudItem = checkNotNull(cloudItem);
    }


    @NonNull
    public EventType getEventType() {
        return mEventType;
    }

    @NonNull
    public CloudItem getCloudItem() {
        return mCloudItem;
    }

    @Override
    public String toString() {
        return "RecordingEvent{" +
                "mEventType=" + mEventType +
                ", mCloudItem=" + mCloudItem +
                '}';
    }
}
