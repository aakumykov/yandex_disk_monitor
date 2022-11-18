package com.github.aakumykov.yandex_disk_monitor.audio_comment_recorder.view_model;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.github.aakumykov.yandex_disk_monitor.audio_comment_recorder.enums.RecorderButton;
import com.github.aakumykov.yandex_disk_monitor.audio_comment_recorder.recording_events.RecordingErrorEvent;
import com.github.aakumykov.yandex_disk_monitor.audio_comment_recorder.recording_events.RecordingEvent;
import com.github.aakumykov.yandex_disk_monitor.audio_comment_recorder.recording_events.RecordingFinishedEvent;
import com.github.aakumykov.yandex_disk_monitor.audio_comment_recorder.recording_events.RecordingStartedEvent;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.other.Event;

import java.io.File;

public class RecorderViewModel extends ViewModel {

    // Управление рекодером
    private final MutableLiveData<Event<RecorderButton>> mRecorderControlMutableLiveData =
            new MutableLiveData<>();

    public LiveData<Event<RecorderButton>> getRecorderControlLiveData() {
        return mRecorderControlMutableLiveData;
    }


    public void onRecorderStartStopButtonClicked(@NonNull CloudItem cloudItem) {
        final RecorderButton recorderButton = new RecorderButton.RecorderButtonStartStop(cloudItem);
        final Event<RecorderButton> event = new Event<>(recorderButton);
        mRecorderControlMutableLiveData.setValue(event);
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

    public void onRecordingError(@NonNull CloudItem cloudItem, @NonNull Throwable e) {
        sendRecordingEvent(new RecordingErrorEvent(cloudItem, e));
    }


    private void sendRecordingEvent(RecordingEvent recordingEvent) {
        mRecordingEventMutableLiveData.postValue(new Event<>(recordingEvent));
    }
}
