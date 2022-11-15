package com.github.aakumykov.yandex_disk_monitor.audio_recorder;

import static com.github.aakumykov.argument_utils.ArgumentUtils.checkNotNull;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.github.aakumykov.simple_audio_recorder_module.SimpleAudioRecorder;
import com.github.aakumykov.simple_audio_recorder_module.iSimpleAudioRecorderCallbacks;
import com.github.aakumykov.yandex_disk_monitor.interfaces.iAudioRecorder;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.recording.RecordFileHelper;

import java.io.File;

public class AudioRecorder implements iAudioRecorder {

    private static final String TAG = AudioRecorder.class.getSimpleName();
    private final SimpleAudioRecorder mSimpleAudioRecorder;
    @Nullable iAudioRecorder.Callbacks mCallbacks;
    @Nullable private CloudItem mCloudItem;
    private final File mAudioDir;
    private File mTargetFile;

    public AudioRecorder(Context context) {

        RecordFileHelper.prepareDirs(context);

        mAudioDir = RecordFileHelper.getRecordDir(context);

        mSimpleAudioRecorder = new SimpleAudioRecorder(context, new iSimpleAudioRecorderCallbacks() {
            @Override
            public void onRecordingStarted() {
                if (null != mCallbacks)
                    mCallbacks.onRecordingStarted(mCloudItem);
            }

            @Override
            public void onRecordingFinished(@NonNull String filePath) {
                if (null != mCallbacks)
                    mCallbacks.onRecordingFinished(mTargetFile, mCloudItem);
            }

            @Override
            public void onRecordingError(@NonNull String errorMsg) {
                if (null != mCallbacks)
                    mCallbacks.onRecordingError(new RuntimeException(errorMsg), mCloudItem);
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
    public void startRecording(@NonNull CloudItem cloudItem) {

        mCloudItem = cloudItem;

        final String fileName = RecordFileHelper.getFileNameFor(cloudItem);
        mTargetFile = new File(mAudioDir, fileName);

        if (!mSimpleAudioRecorder.isRecordingNow())
            mSimpleAudioRecorder.startRecording(mTargetFile.getAbsolutePath());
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
    public void setCallbacks(@NonNull iAudioRecorder.Callbacks callbacks) {
        mCallbacks = checkNotNull(callbacks);
    }



}
