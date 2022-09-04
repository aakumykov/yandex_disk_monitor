package com.github.aakumykov.yandex_disk_monitor.basics.page_view_state;

import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;

public class ErrorPageState extends PageState {

    private final Throwable mThrowable;

    public ErrorPageState(Throwable t) {
        super(Mode.ERROR);
        mThrowable = t;
    }

    public String getMessage() {
        return ExceptionUtils.getErrorMessage(mThrowable);
    }
}
