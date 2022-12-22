package com.github.aakumykov.yandex_disk_monitor.audio_comment_recorder.recorder_view_model2;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.app_preferences.AppPreferences;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.other.SimpleTextMessage;
import com.github.aakumykov.yandex_disk_monitor.other.SingleLiveEvent;
import com.github.aakumykov.yandex_disk_monitor.repository.room.CloudItemRecorderDAO;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.SoundUploadingStarter;

import java.io.File;

public class RecorderViewModel2 extends ViewModel {

    private final AppPreferences mAppPreferences;
    private final SoundUploadingStarter mSoundUploadingStarter;
    private final CloudItemRecorderDAO mCloudItemRecorderDAO;
    // TODO: предоставлять SingleLiveEvent<RecorderEvent> через Dagger...
    private final SingleLiveEvent<RecorderEvent> mRecorderEventSingleLiveEvent = new SingleLiveEvent<>();
    private CloudItem mTargetCloudItem;
    private final MutableLiveData<Boolean> mRecorderIsActiveMutableLiveData = new MutableLiveData<>();


    public RecorderViewModel2(AppPreferences appPreferences,
                              CloudItemRecorderDAO cloudItemRecorderDAO,
                              SoundUploadingStarter soundUploadingStarter) {
        mAppPreferences = appPreferences;
        mCloudItemRecorderDAO = cloudItemRecorderDAO;
        mSoundUploadingStarter = soundUploadingStarter;
    }


    public LiveData<RecorderEvent> getRecorderEventLiveData() {
        return mRecorderEventSingleLiveEvent;
    }

    public void onStartRecordingRequested(@NonNull CloudItem cloudItem) {
        if (isAuthorized()) {
            mTargetCloudItem = cloudItem;
            sendRecorderCommand(RecorderEvent.START(mTargetCloudItem));
            // FIXME: убрать
            mRecorderIsActiveMutableLiveData.setValue(true);
        }
        else
            sendRecorderCommand(RecorderEvent.ERROR(new SimpleTextMessage(R.string.RECORDER_not_authorized), mTargetCloudItem));
    }

    public void onStopRecordingRequested() {
        sendRecorderCommand(RecorderEvent.STOP(mTargetCloudItem));
        // FIXME: убрать
        mRecorderIsActiveMutableLiveData.setValue(false);
    }


    public void onRecordingStarted() {
        mCloudItemRecorderDAO.markItemIsRecording(mTargetCloudItem.id);
        sendRecorderCommand(RecorderEvent.IS_STARTED(mTargetCloudItem));
        mRecorderIsActiveMutableLiveData.postValue(true);
    }

    public void onRecordingFinished(@NonNull File file) {
        sendRecorderCommand(RecorderEvent.IS_STOPPED(mTargetCloudItem));
        mRecorderIsActiveMutableLiveData.postValue(false);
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

    public LiveData<Boolean> getRecorderIsActiveLiveData() {
        return mRecorderIsActiveMutableLiveData;
    }
}
