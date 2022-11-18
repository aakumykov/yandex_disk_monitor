package com.github.aakumykov.yandex_disk_monitor.audio_comment_recorder.comment_recorder;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

import java.io.File;

public interface CommentRecorderCallbacks {

    void onCommentRecordingStarted(@NonNull CloudItem cloudItem);
    void onCommentRecordingFinished(@NonNull CloudItem cloudItem, @NonNull File recordedFile);
    void onCommentRecordingError(@NonNull CloudItem cloudItem, @NonNull Throwable error);
    void onCommentSoundAmplitudeChanged(double amplitudeValue);
}
