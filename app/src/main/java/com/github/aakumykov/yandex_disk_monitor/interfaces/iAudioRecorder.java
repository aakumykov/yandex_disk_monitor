package com.github.aakumykov.yandex_disk_monitor.interfaces;

import androidx.annotation.NonNull;

import java.io.File;
import java.io.FileNotFoundException;

public interface iAudioRecorder {

    void startRecording(@NonNull File targetFile) throws FileNotFoundException, NullPointerException;
    void stopRecording();
    boolean isRecordingNow();
    void setCallbacks(@NonNull Callbacks callbacks);

    interface Callbacks {
        void onRecordingStarted();
        void onRecordingFinished(@NonNull File fileWithRecord);
        void onRecordingError(Throwable throwable);
        void onSoundAmplitudeChanged(double value);
    }
}
