package com.github.aakumykov.yandex_disk_monitor.recorder.sound_recorder;

import androidx.annotation.NonNull;

import java.io.File;
import java.io.FileNotFoundException;

public interface AudioRecorder {
    void startRecording(@NonNull File targetFile) throws NullPointerException, FileNotFoundException;
    void stopRecording();
    boolean isRecordingNow();
}
