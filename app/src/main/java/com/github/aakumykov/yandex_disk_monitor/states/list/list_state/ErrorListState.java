package com.github.aakumykov.yandex_disk_monitor.states.list.list_state;

import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;

public class ErrorListState extends ListState {

    private final Throwable mThrowable;

    public ErrorListState(Throwable t) {
        super(Mode.ERROR);
        mThrowable = t;
    }

    public String getMessage() {
        return ExceptionUtils.getErrorMessage(mThrowable);
    }
}
