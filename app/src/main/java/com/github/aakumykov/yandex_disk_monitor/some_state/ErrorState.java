package com.github.aakumykov.yandex_disk_monitor.some_state;

import com.github.aakumykov.yandex_disk_monitor.enums.OpState;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;

public abstract class ErrorState extends AbstractState {

    private final Throwable mError;

    public ErrorState(Throwable error) {
        super(OpState.ERROR);
        mError = error;
    }

    public Throwable getError() {
        return mError;
    }

    public String getErrorMessage() {
        return ExceptionUtils.getErrorMessage(mError);
    }

}
