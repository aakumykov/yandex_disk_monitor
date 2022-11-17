package com.github.aakumykov.yandex_disk_monitor.audio_comment_recorder.enums;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public abstract class RecorderAction {

    private final Command command;

    protected RecorderAction(Command command) {
        this.command = command;
    }

    public Command getCommand() {
        return command;
    }


    public static class RecorderActionStart extends RecorderAction {
        @NonNull
        private final CloudItem mCloudItem;

        protected RecorderActionStart(@NonNull CloudItem cloudItem) {
            super(Command.START);
            mCloudItem = cloudItem;
        }

        public CloudItem getItem() {
            return mCloudItem;
        }
    }

    public static class RecorderActionStop extends RecorderAction {
        protected RecorderActionStop() {
            super(Command.STOP);
        }
    }


    public enum Command {
        START,
        STOP
    }
}
