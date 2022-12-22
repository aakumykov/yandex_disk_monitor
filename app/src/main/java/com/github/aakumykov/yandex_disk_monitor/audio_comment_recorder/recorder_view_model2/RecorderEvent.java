package com.github.aakumykov.yandex_disk_monitor.audio_comment_recorder.recorder_view_model2;

import android.content.Context;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.interfaces.TextMessage;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public abstract class RecorderEvent {

    public static RecorderEvent STOP(@NonNull CloudItem targetCloudItem) {
        return new StopRecordingCmd(targetCloudItem);
    }

    public static RecorderEvent ERROR(TextMessage errorMsg, @NonNull CloudItem targetCloudItem) {
        return new RecorderEvent.Error(errorMsg, targetCloudItem);
    }

    public static RecorderEvent START(@NonNull CloudItem targetCloudItem) {
        return new StartRecordingCmd(targetCloudItem);
    }

    public static RecorderEvent IS_STARTED(@NonNull CloudItem targetCloudItem) {
        return new RecorderEvent.RecordingIsStarted(targetCloudItem);
    }

    public static RecorderEvent IS_STOPPED(@NonNull CloudItem targetCloudItem) {
        return new RecorderEvent.RecordingIsStopped(targetCloudItem);
    }


    @NonNull private final Mode mMode;
    @NonNull private final CloudItem mTargetCloudItem;

    protected RecorderEvent(@NonNull Mode mode, @NonNull CloudItem targetCloudItem) {
        mMode = mode;
        mTargetCloudItem = targetCloudItem;
    }

    @NonNull
    public CloudItem getTargetCloudItem() {
        return mTargetCloudItem;
    }

    @NonNull
    public Mode getMode() {
        return mMode;
    }

    public static class StartRecordingCmd extends RecorderEvent {
        public StartRecordingCmd(@NonNull CloudItem cloudItem) {
            super(Mode.START_REQUESTED, cloudItem);
        }
    }

    public static class StopRecordingCmd extends RecorderEvent {
        public StopRecordingCmd(@NonNull CloudItem cloudItem) {
            super(Mode.STOP_REQUESTED, cloudItem);
        }
    }

    public static class RecordingIsStarted extends RecorderEvent {
        public RecordingIsStarted(@NonNull CloudItem targetCloudItem) {
            super(Mode.IS_STARTED, targetCloudItem);
        }
    }

    public static class RecordingIsStopped extends RecorderEvent {
        public RecordingIsStopped(@NonNull CloudItem targetCloudItem) {
            super(Mode.IS_STOPPED, targetCloudItem);
        }
    }

    public static class Error extends RecorderEvent {

        private final TextMessage mTextMessage;

        public Error(TextMessage errorMessage, @NonNull CloudItem cloudItem) {
            super(Mode.ERROR, cloudItem);
            mTextMessage = errorMessage;
        }

        public String getErrorMessage(Context context) {
            return mTextMessage.getText(context);
        }
    }


    public enum Mode {
        START_REQUESTED,
        STOP_REQUESTED,
        IS_STARTED,
        IS_STOPPED,
        ERROR
    }
}
