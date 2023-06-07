package com.github.aakumykov.yandex_disk_monitor.msg;

import com.github.aakumykov.yandex_disk_monitor.R;

public class AlertMsg extends LogMsg {

    public AlertMsg(String text) {
        super(text);
    }

    @Override
    public int getColorId() {
        return R.color.alert_msg;
    }

    @Override
    protected String className() {
        return AlertMsg.class.getSimpleName();
    }
}
