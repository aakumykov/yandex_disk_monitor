package com.github.aakumykov.yandex_disk_monitor.audio_comment_recorder;

public abstract class RecorderEvent2 {

    public final Mode mode;

    protected RecorderEvent2(Mode mode) {
        this.mode = mode;
    }


    public static RecorderEvent2 STARTED() {
        return new Started();
    }

    public static RecorderEvent2 FINISHED() {
        return new Finished();
    }



    public enum Mode {
        RECORDING_STARTED,
        RECORDING_FINISHED,
        RECORDING_ERROR
    }


    public static class Started extends RecorderEvent2 {
        public Started() {
            super(Mode.RECORDING_STARTED);
        }
    }

    public static class Finished extends RecorderEvent2 {
        public Finished() {
            super(Mode.RECORDING_FINISHED);
        }
    }

    public static class Error extends RecorderEvent2 {
        private final Throwable mThrowable;
        public Error(Throwable throwable) {
            super(Mode.RECORDING_ERROR);
            mThrowable = throwable;
        }
        public Throwable getError() {
            return mThrowable;
        }
    }
}
