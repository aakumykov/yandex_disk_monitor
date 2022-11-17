package com.github.aakumykov.yandex_disk_monitor.audio_comment_recorder.comment_recorder;

import static com.github.aakumykov.argument_utils.ArgumentUtils.checkNotNull;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.github.aakumykov.simple_audio_recorder.AudioRecorder;
import com.github.aakumykov.simple_audio_recorder.SimpleAudioRecorder;
import com.github.aakumykov.yandex_disk_monitor.config.RecorderConfig;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

import java.io.File;

public class CommentRecorder {

    private final AudioRecorder mAudioRecorder;
    @NonNull private final File mCacheDir;
    @Nullable private CommentRecorderCallbacks mCallbacks;
    private CloudItem mTargetCloudItem;
    private File mTargetFile;


    public CommentRecorder(@NonNull File audioCacheDir) {

        mCacheDir = checkNotNull(audioCacheDir);

        mAudioRecorder = new SimpleAudioRecorder();

        mAudioRecorder.setCallbacks(new AudioRecorder.Callbacks() {
            @Override
            public void onRecordingStarted() {
                if (null != mCallbacks)
                    mCallbacks.onRecordingStarted(mTargetCloudItem);
            }

            @Override
            public void onRecordingFinished(@NonNull File recordedFile) {
                if (null != mCallbacks)
                    mCallbacks.onRecordingFinished(mTargetCloudItem, recordedFile);
            }

            @Override
            public void onRecordingError(@NonNull Exception e) {
                if (null != mCallbacks)
                    mCallbacks.onRecordingError(mTargetCloudItem, e);
            }

            @Override
            public void onSoundAmplitudeChanged(double amplitudeValue) {
                if (null != mCallbacks)
                    mCallbacks.onSoundAmplitudeChanged(amplitudeValue);
            }
        });
    }


    public void setCallbacks(@NonNull CommentRecorderCallbacks callbacks) {
        mCallbacks = checkNotNull(callbacks);
    }

    public void startRecordingAudioFor(@NonNull CloudItem cloudItem) {

        if (mAudioRecorder.isRecordingNow())
            return;

        mTargetCloudItem = checkNotNull(cloudItem);
        prepareTargetFile(cloudItem);

        mAudioRecorder.startRecording(mTargetFile);
    }

    public void finishRecordingAudio() {

        if (!mAudioRecorder.isRecordingNow())
            return;

        mAudioRecorder.stopRecording();

        if (null != mCallbacks)
            mCallbacks.onRecordingFinished(mTargetCloudItem, mTargetFile);
    }


    private void prepareTargetFile(CloudItem cloudItem) {
        final String fileName = cloudItem.id + "/" + RecorderConfig.FILE_EXTENSION;
        mTargetFile = new File(mCacheDir, fileName);
    }
}
