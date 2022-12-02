package com.github.aakumykov.yandex_disk_monitor.some_state;

import com.github.aakumykov.yandex_disk_monitor.enums.OpState;

public abstract class BusyState extends AbstractState{

    protected BusyState() {
        super(OpState.BUSY);
    }
}
