package com.github.aakumykov.yandex_disk_monitor.events;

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

    public final static class StopRequested extends RecordingEvent {
        public StopRequested(CloudItem cloudItem) {
            super(Mode.STOP_REQUESTED, cloudItem);
        }
    }


    public final static class Started extends RecordingEvent {
        public Started(CloudItem cloudItem) {
            super(Mode.STARTED, cloudItem);
        }
    }

    public final static class Stopped extends RecordingEvent {
        public Stopped(CloudItem cloudItem) {
            super(Mode.STOPPED, cloudItem);
        }
    }


    public final static class Error extends RecordingEvent {
        private final Throwable mThrowable;
        public Error(CloudItem cloudItem, Throwable throwable) {
            super(Mode.ERROR, cloudItem);
            mThrowable = throwable;
        }
        public Throwable getThrowable() {
            return mThrowable;
        }
    }



    public enum Mode {
        START_REQUESTED,
        STOP_REQUESTED,
        STARTED,
        STOPPED,
        ERROR
    }
}
