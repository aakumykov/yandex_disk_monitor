package com.github.aakumykov.yandex_disk_monitor.msg;

import com.github.aakumykov.yandex_disk_monitor.R;

public class WarnMsg extends LogMsg {

    public WarnMsg(String text) {
        super(text);
    }

    @Override
    public int getColorId() {
        return R.color.warn_msg;
    }

    @Override
    protected String className() {
        return WarnMsg.class.getSimpleName();
    }
}
