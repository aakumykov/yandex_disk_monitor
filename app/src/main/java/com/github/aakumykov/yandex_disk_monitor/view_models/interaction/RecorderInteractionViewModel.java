package com.github.aakumykov.yandex_disk_monitor.view_models.interaction;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.github.aakumykov.yandex_disk_monitor.audio_comment_recorder.RecorderEvent2;
import com.github.aakumykov.yandex_disk_monitor.other.SingleLiveEvent;

public class RecorderInteractionViewModel extends ViewModel {

    private final SingleLiveEvent<RecorderEvent2> mRecorderEventsSingleLiveEvent = new SingleLiveEvent<>();


    public LiveData<RecorderEvent2> getRecorderEvents() {
        return mRecorderEventsSingleLiveEvent;
    }

    public void sendRecorderEvent2(RecorderEvent2 event) {
        mRecorderEventsSingleLiveEvent.setValue(event);
    }

}
