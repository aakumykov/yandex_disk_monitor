package com.github.aakumykov.yandex_disk_monitor.recorder.sound_recorder;

import android.media.AudioFormat;
import android.media.MediaRecorder;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.concurrent.atomic.AtomicBoolean;

import omrecorder.AudioChunk;
import omrecorder.AudioRecordConfig;
import omrecorder.OmRecorder;
import omrecorder.PullTransport;
import omrecorder.PullableSource;
import omrecorder.Recorder;

public class SimpleAudioRecorder implements AudioRecorder {

    private static final String TAG = SimpleAudioRecorder.class.getSimpleName();
    @Nullable private File mTargetFile;
    private final AtomicBoolean mIsRecordingNow = new AtomicBoolean(false);
    private final Recorder mRecorder;


    public SimpleAudioRecorder() {
        mRecorder = OmRecorder.wav(
                new PullTransport.Default(mic(), new PullTransport.OnAudioChunkPulledListener() {
                    @Override public void onAudioChunkPulled(AudioChunk audioChunk) {
                        double amplitude = audioChunk.maxAmplitude();
//                        if (null != mCallbacks)
//                            mCallbacks.onAmplitude(amplitude);
                    }
                }),
                mTargetFile
        );
    }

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


    @NonNull
    private PullableSource.Default mic() {
        return new PullableSource.Default(
                new AudioRecordConfig.Default(
                        MediaRecorder.AudioSource.MIC, AudioFormat.ENCODING_PCM_16BIT,
                        AudioFormat.CHANNEL_IN_MONO, 44100
                )
        );
    }
}
