package com.github.aakumykov.yandex_disk_monitor.some_state;

import com.github.aakumykov.yandex_disk_monitor.enums.OpState;

public abstract class SuccessState extends AbstractState {

    public SuccessState() {
        super(OpState.SUCCESS);
    }
}
