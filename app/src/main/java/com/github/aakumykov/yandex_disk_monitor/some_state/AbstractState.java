package com.github.aakumykov.yandex_disk_monitor.some_state;

import com.github.aakumykov.yandex_disk_monitor.enums.OpState;

public abstract class AbstractState {

    private final OpState mOpState;

    protected AbstractState(OpState opState) {
        mOpState = opState;
    }

    public OpState getOpState() {
        return mOpState;
    }
}
