package com.github.aakumykov.yandex_disk_monitor.basics.page_view_state;

public abstract class PageState {

    public final Mode mode;

    protected PageState(Mode mode) {
        this.mode = mode;
    }

    public enum Mode {
        PROGRESS,
        IDLE,
        ERROR
    }
}
