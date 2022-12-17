package com.github.aakumykov.yandex_disk_monitor.recorder2;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.app_preferences.AppPreferences;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.other.SimpleTextMessage;
import com.github.aakumykov.yandex_disk_monitor.other.SingleLiveEvent;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.SoundUploadingStarter;

import java.io.File;

public class RecorderViewModel2 extends ViewModel {

    private final AppPreferences mAppPreferences;
    private CloudItem mTargetCloudItem;
    private final SoundUploadingStarter mSoundUploadingStarter;
    // TODO: предоставлять SingleLiveEvent<RecorderEvent> через Dagger...
    private final SingleLiveEvent<RecorderEvent> mRecorderEventSingleLiveEvent = new SingleLiveEvent<>();


    public RecorderViewModel2(AppPreferences appPreferences,
                              SoundUploadingStarter soundUploadingStarter) {
        mAppPreferences = appPreferences;
        mSoundUploadingStarter = soundUploadingStarter;
    }

    public void onStartRecordingRequested(@NonNull CloudItem cloudItem) {
        if (isAuthorized()) {
            mTargetCloudItem = cloudItem;
            sendRecorderCommand(RecorderEvent.START(mTargetCloudItem));
        }
        else
            sendRecorderCommand(RecorderEvent.ERROR(new SimpleTextMessage(R.string.RECORDER_not_authorized), mTargetCloudItem));
    }

    public void onStopRecordingRequested() {
        sendRecorderCommand(RecorderEvent.STOP(mTargetCloudItem));
    }


    public void onRecordingStarted() {
        sendRecorderCommand(RecorderEvent.IS_STARTED(mTargetCloudItem));
    }

    public void onRecordingFinished(@NonNull File file) {
        sendRecorderCommand(RecorderEvent.IS_STOPPED(mTargetCloudItem));
        processRecordedFile(file);
    }


    private boolean isAuthorized() {
        return null != mAppPreferences.getYandexAuthToken();
    }

    private void sendRecorderCommand(RecorderEvent recorderEvent) {
        mRecorderEventSingleLiveEvent.setValue(recorderEvent);
    }

    private void processRecordedFile(File file) {
        mSoundUploadingStarter.uploadSoundForItem(file, mTargetCloudItem);
    }
}
