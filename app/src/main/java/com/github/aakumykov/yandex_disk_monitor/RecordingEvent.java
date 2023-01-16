package com.github.aakumykov.yandex_disk_monitor;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public abstract class RecordingEvent {

    public final Mode mode;
    public final CloudItem cloudItem;

    public RecordingEvent(Mode mode, CloudItem cloudItem) {
        this.mode = mode;
        this.cloudItem = cloudItem;
    }


    public final static class StartRequested extends RecordingEvent {
        public StartRequested(CloudItem cloudItem) {
            super(Mode.START_REQUESTED, cloudItem);
        }
    }

    public final static class FinishRequested extends RecordingEvent {
        public FinishRequested(CloudItem cloudItem) {
            super(Mode.FINISH_REQUESTED, cloudItem);
        }
    }


    public final static class Started extends RecordingEvent {
        public Started(CloudItem cloudItem) {
            super(Mode.STARTED, cloudItem);
        }
    }

    public final static class Finished extends RecordingEvent {
        public Finished(CloudItem cloudItem) {
            super(Mode.STOPPED, cloudItem);
        }
    }



    public enum Mode {
        START_REQUESTED,
        FINISH_REQUESTED,
        STARTED,
        STOPPED
    }
}
