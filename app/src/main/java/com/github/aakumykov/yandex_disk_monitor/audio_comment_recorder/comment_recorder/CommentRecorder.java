package com.github.aakumykov.yandex_disk_monitor.audio_comment_recorder.comment_recorder;

import static com.github.aakumykov.argument_utils.ArgumentUtils.checkNotNull;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.github.aakumykov.simple_audio_recorder.AudioRecorder;
import com.github.aakumykov.simple_audio_recorder.SimpleAudioRecorder;
import com.github.aakumykov.yandex_disk_monitor.config.RecorderConfig;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;

import java.io.File;

public class CommentRecorder {

    private static final String TAG = CommentRecorder.class.getSimpleName();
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
                    mCallbacks.onCommentRecordingStarted(mTargetCloudItem);
            }

            @Override
            public void onRecordingFinished(@NonNull File recordedFile) {
                if (null != mCallbacks)
                    mCallbacks.onCommentRecordingFinished(mTargetCloudItem, recordedFile);
            }

            @Override
            public void onRecordingError(@NonNull Exception e) {
                if (null != mCallbacks)
                    mCallbacks.onCommentRecordingError(mTargetCloudItem, e);
            }

            @Override
            public void onSoundAmplitudeChanged(double amplitudeValue) {
                if (null != mCallbacks)
                    mCallbacks.onCommentSoundAmplitudeChanged(amplitudeValue);
            }
        });
    }


    public void setCallbacks(@NonNull CommentRecorderCallbacks callbacks) {
        mCallbacks = checkNotNull(callbacks);
    }

    public void startRecordingFor(@NonNull CloudItem cloudItem) {

        if (mAudioRecorder.isRecordingNow())
            return;

        mTargetCloudItem = checkNotNull(cloudItem);
        prepareTargetFileAndDir(cloudItem);

        try {
            mAudioRecorder.startRecording(mTargetFile);
        }
        catch (Exception e) {
            Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);

            if (null != mCallbacks)
                mCallbacks.onCommentRecordingError(mTargetCloudItem, e);
        }
    }

    public void finishRecording() {

        if (!mAudioRecorder.isRecordingNow())
            return;

        mAudioRecorder.stopRecording();

        if (null != mCallbacks)
            mCallbacks.onCommentRecordingFinished(mTargetCloudItem, mTargetFile);
    }

    public boolean isRecordingNow() {
        return mAudioRecorder.isRecordingNow();
    }

    public void cancelRecording() {
        if (mAudioRecorder.isRecordingNow()) {

            Log.w(TAG, "Отмена звукозаписи.");
            mAudioRecorder.stopRecording();

            if (mTargetFile.delete())
                Log.w(TAG, "Временный файл с записью ("+mTargetFile+") удалён.");
            else
                Log.w(TAG, "Временный файл с записью ("+mTargetFile+") не удалён.");
        }
    }


    private void prepareTargetFileAndDir(CloudItem cloudItem) {

        if (!mCacheDir.exists() && !mCacheDir.mkdir())
            Log.e(TAG, "Не удалось создать каталог '"+mCacheDir.getAbsolutePath()+"'");

        final String fileName = cloudItem.id + "." + RecorderConfig.FILE_EXTENSION;

        mTargetFile = new File(mCacheDir, fileName);
    }

}
