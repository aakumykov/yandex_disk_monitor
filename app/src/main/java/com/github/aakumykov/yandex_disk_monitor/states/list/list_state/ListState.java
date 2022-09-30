package com.github.aakumykov.yandex_disk_monitor.states.list.list_state;

public abstract class ListState {

    public final Mode mode;

    protected ListState(Mode mode) {
        this.mode = mode;
    }

    public enum Mode {
        PROGRESS,
        IDLE,
        ERROR
    }
}
