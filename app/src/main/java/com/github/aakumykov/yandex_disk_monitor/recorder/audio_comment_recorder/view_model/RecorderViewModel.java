package com.github.aakumykov.yandex_disk_monitor.recorder.audio_comment_recorder.view_model;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.other.Event;
import com.github.aakumykov.yandex_disk_monitor.recorder.audio_comment_recorder.enums.RecorderControl;
import com.github.aakumykov.yandex_disk_monitor.recorder.audio_comment_recorder.recording_events.RecordingErrorEvent;
import com.github.aakumykov.yandex_disk_monitor.recorder.audio_comment_recorder.recording_events.RecordingEvent;
import com.github.aakumykov.yandex_disk_monitor.recorder.audio_comment_recorder.recording_events.RecordingFinishedEvent;
import com.github.aakumykov.yandex_disk_monitor.recorder.audio_comment_recorder.recording_events.RecordingStartedEvent;

import java.io.File;

public class RecorderViewModel extends ViewModel {

    // Управление рекодером
    private final MutableLiveData<Event<RecorderControl>> mRecorderControlMutableLiveData =
            new MutableLiveData<>();

    public LiveData<Event<RecorderControl>> getRecorderControlLiveData() {
        return mRecorderControlMutableLiveData;
    }

    public void onStartRecordingClicked(@NonNull CloudItem cloudItem) {

    }

    public void onStopRecordingClicked(@NonNull CloudItem cloudItem) {

    }



    // События записи
    private final MutableLiveData<Event<RecordingEvent>> mRecordingEventMutableLiveData =
            new MutableLiveData<>();

    public LiveData<Event<RecordingEvent>> getRecorderWorkLiveData() {
        return mRecordingEventMutableLiveData;
    }

    public void onRecordingStarted(@NonNull CloudItem cloudItem) {
        sendRecordingEvent(new RecordingStartedEvent(cloudItem));
    }

    public void onRecordingFinished(@NonNull CloudItem cloudItem, @NonNull File file) {
        sendRecordingEvent(new RecordingFinishedEvent(cloudItem, file));
    }

    public void onRecordingError(@NonNull CloudItem cloudItem, @NonNull Exception e) {
        sendRecordingEvent(new RecordingErrorEvent(cloudItem, e));
    }


    private void sendRecordingEvent(RecordingEvent recordingEvent) {
        mRecordingEventMutableLiveData.postValue(new Event<>(recordingEvent));
    }
}
