package com.github.aakumykov.yandex_disk_monitor.msg;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;

public class ErrorMsg extends LogMsg {

    public ErrorMsg(String text) {
        super(text);
    }
    
    public ErrorMsg(Exception exception) {
        super(ExceptionUtils.getErrorMessage(exception));
    }

    @Override
    public int getColorId() {
        return R.color.error_msg;
    }

    @Override
    protected String className() {
        return ErrorMsg.class.getSimpleName();
    }
}
