package com.github.aakumykov.yandex_disk_monitor.audio_recorder;

import static com.github.aakumykov.argument_utils.ArgumentUtils.checkNotNull;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.github.aakumykov.simple_audio_recorder_module.SimpleAudioRecorder;
import com.github.aakumykov.simple_audio_recorder_module.iSimpleAudioRecorderCallbacks;
import com.github.aakumykov.yandex_disk_monitor.interfaces.iAudioRecorder;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;

import java.io.File;
import java.io.FileNotFoundException;

public class AudioRecorder implements iAudioRecorder {

    private static final String TAG = AudioRecorder.class.getSimpleName();
    private final SimpleAudioRecorder mSimpleAudioRecorder;
    @Nullable iAudioRecorder.Callbacks mCallbacks;


    public AudioRecorder(Context context) {

        mSimpleAudioRecorder = new SimpleAudioRecorder(context, new iSimpleAudioRecorderCallbacks() {
            @Override
            public void onRecordingStarted() {
                if (null != mCallbacks)
                    mCallbacks.onRecordingStarted();
            }

            @Override
            public void onRecordingFinished(@NonNull String filePath) {
                if (null != mCallbacks)
                    mCallbacks.onRecordingFinished(new File(filePath));
            }

            @Override
            public void onRecordingError(@NonNull String errorMsg) {
                if (null != mCallbacks)
                    mCallbacks.onRecordingError(new RuntimeException(errorMsg));
                Log.e(TAG, errorMsg);
            }

            @Override
            public void onAmplitudeChanged(double value) {
                if (null != mCallbacks)
                    mCallbacks.onSoundAmplitudeChanged(value);
            }
        });
    }


    @Override
    public void startRecording(@NonNull File targetFile) throws FileNotFoundException, NullPointerException {

        try {
            checkNotNull(targetFile);
        } catch (NullPointerException e) {
            Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
            throw e;
        }

        if (!targetFile.exists()) {
            Log.e(TAG, "Файл '"+targetFile.getAbsolutePath()+"' не найден");
            throw new FileNotFoundException(targetFile.getAbsolutePath());
        }

        if (!mSimpleAudioRecorder.isRecordingNow())
            mSimpleAudioRecorder.startRecording(targetFile.getAbsolutePath());
    }

    @Override
    public void stopRecording() {
        if (mSimpleAudioRecorder.isRecordingNow())
            mSimpleAudioRecorder.stopRecording();
    }

    @Override
    public boolean isRecordingNow() {
        return mSimpleAudioRecorder.isRecordingNow();
    }

    @Override
    public void setCallbacks(@NonNull Callbacks callbacks) {
        mCallbacks = checkNotNull(callbacks);
    }
}
