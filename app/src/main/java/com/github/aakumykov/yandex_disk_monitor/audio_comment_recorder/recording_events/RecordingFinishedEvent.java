package com.github.aakumykov.yandex_disk_monitor.audio_comment_recorder.recording_events;

import static com.github.aakumykov.argument_utils.ArgumentUtils.checkNotNull;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

import java.io.File;

public class RecordingFinishedEvent extends RecordingEvent {

    @NonNull
    private final File mFile;

    public RecordingFinishedEvent(@NonNull CloudItem cloudItem, @NonNull File file) {
        super(EventType.FINISH, cloudItem);
        mFile = checkNotNull(file);
    }

    @NonNull
    public File getFile() {
        return mFile;
    }
}
