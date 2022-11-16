package com.github.aakumykov.yandex_disk_monitor.recorder.audio_comment_recorder.recording_events;

import static com.github.aakumykov.argument_utils.ArgumentUtils.checkNotNull;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public abstract class RecordingEvent {

    @NonNull
    private final CloudItem mCloudItem;

    public RecordingEvent(@NonNull CloudItem cloudItem) {
        mCloudItem = checkNotNull(cloudItem);
    }
}
