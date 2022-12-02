package com.github.aakumykov.yandex_disk_monitor.some_state;

import com.github.aakumykov.yandex_disk_monitor.enums.OpState;
import com.github.aakumykov.yandex_disk_monitor.interfaces.TextMessage;

public abstract class ErrorState extends AbstractState {

    private final TextMessage mErrorMessage;

    public ErrorState(TextMessage errorMessage) {
        super(OpState.ERROR);
        mErrorMessage = errorMessage;
    }

    public TextMessage getErrorMessage() {
        return mErrorMessage;
    }
}
