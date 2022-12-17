package com.github.aakumykov.yandex_disk_monitor.recorder2;

import android.content.Context;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.interfaces.TextMessage;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public abstract class RecorderEvent {

    public static RecorderEvent STOP(@NonNull CloudItem targetCloudItem) {
        return new RecorderEvent.StopRecording(targetCloudItem);
    }

    public static RecorderEvent ERROR(TextMessage errorMsg, @NonNull CloudItem targetCloudItem) {
        return new RecorderEvent.Error(errorMsg, targetCloudItem);
    }

    public static RecorderEvent START(@NonNull CloudItem targetCloudItem) {
        return new RecorderEvent.StartRecording(targetCloudItem);
    }

    public static RecorderEvent IS_STARTED(@NonNull CloudItem targetCloudItem) {
        return new RecorderEvent.RecordingIsStarted(targetCloudItem);
    }

    public static RecorderEvent IS_STOPPED(@NonNull CloudItem targetCloudItem) {
        return new RecorderEvent.RecordingIsStopped(targetCloudItem);
    }


    @NonNull private final CloudItem mTargetCloudItem;

    protected RecorderEvent(@NonNull CloudItem targetCloudItem) {
        mTargetCloudItem = targetCloudItem;
    }

    @NonNull
    public CloudItem getTargetCloudItem() {
        return mTargetCloudItem;
    }


    public static class StartRecording extends RecorderEvent {
        public StartRecording(@NonNull CloudItem cloudItem) {
            super(cloudItem);
        }
    }

    public static class StopRecording extends RecorderEvent {
        public StopRecording(@NonNull CloudItem cloudItem) {
            super(cloudItem);
        }
    }

    public static class RecordingIsStarted extends RecorderEvent {
        public RecordingIsStarted(@NonNull CloudItem targetCloudItem) {
            super(targetCloudItem);
        }
    }

    public static class RecordingIsStopped extends RecorderEvent {
        public RecordingIsStopped(@NonNull CloudItem targetCloudItem) {
            super(targetCloudItem);
        }
    }

    public static class Error extends RecorderEvent {

        private final TextMessage mTextMessage;

        public Error(TextMessage errorMessage, @NonNull CloudItem cloudItem) {
            super(cloudItem);
            mTextMessage = errorMessage;
        }

        public String getErrorMessage(Context context) {
            return mTextMessage.getText(context);
        }
    }
}
