package com.github.aakumykov.yandex_disk_monitor.recorder.sound_recorder;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.concurrent.atomic.AtomicBoolean;

public class SimpleAudioRecorder implements AudioRecorder {

    private static final String TAG = SimpleAudioRecorder.class.getSimpleName();
    @Nullable private File mTargetFile;
    private final AtomicBoolean mIsRecordingNow = new AtomicBoolean(false);


    @Override
    public void startRecording(@NonNull File targetFile) throws NullPointerException, FileNotFoundException {

        if (null == targetFile)
            throw new NullPointerException("Аргумент не может быть null");

        if (!targetFile.exists())
            throw new FileNotFoundException("Файл не найден: "+targetFile.getAbsolutePath());

        if (mIsRecordingNow.get()) {
            Log.w(TAG, "startRecording: запись уже идёт");
            return;
        }


    }

    @Override
    public void stopRecording() {
        if (!mIsRecordingNow.get())
            return;


    }

    @Override
    public boolean isRecordingNow() {
        return mIsRecordingNow.get();
    }
}
