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

    // ========== "Кнопки" управления рекодером =========
    private final MutableLiveData<Event<RecorderButton>> mRecorderControlEventMutableLiveData = new MutableLiveData<>();

    public LiveData<Event<RecorderButton>> getRecorderControlEventLiveData() {
        return mRecorderControlEventMutableLiveData;
    }

    public void onRecorderStartStopButtonClicked(@NonNull CloudItem cloudItem) {
        final RecorderButton recorderButton = new RecorderButton.RecorderButtonStartStop(cloudItem);
        final Event<RecorderButton> event = new Event<>(recorderButton);
        mRecorderControlEventMutableLiveData.setValue(event);
    }



    // ========= События работы рекодера =========
    private final MutableLiveData<Event<RecordingEvent>> mRecorderWorkEventMutableLiveData = new MutableLiveData<>();

    public LiveData<Event<RecordingEvent>> getRecorderWorkEventLiveData() {
        return mRecorderWorkEventMutableLiveData;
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
        mRecorderWorkEventMutableLiveData.postValue(new Event<>(recordingEvent));
    }
}
