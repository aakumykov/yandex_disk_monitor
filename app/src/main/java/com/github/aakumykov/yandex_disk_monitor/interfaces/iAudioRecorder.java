package com.github.aakumykov.yandex_disk_monitor.interfaces;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

import java.io.File;

public interface iAudioRecorder {

    void startRecording(CloudItem cloudItem);
    void stopRecording();
    boolean isRecordingNow();
    void setCallbacks(@NonNull Callbacks callbacks);

    interface Callbacks {
        void onRecordingStarted(@NonNull CloudItem cloudItem);
        void onRecordingFinished(@NonNull File fileWithRecord, @NonNull CloudItem cloudItem);
        void onRecordingError(Throwable throwable, @NonNull CloudItem cloudItem);
        void onSoundAmplitudeChanged(double value);
    }
}
