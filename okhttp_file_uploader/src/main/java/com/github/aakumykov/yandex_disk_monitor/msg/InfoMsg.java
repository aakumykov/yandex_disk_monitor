package com.github.aakumykov.yandex_disk_monitor.msg;

import com.github.aakumykov.yandex_disk_monitor.R;

public class InfoMsg extends LogMsg {

    public InfoMsg(String text) {
        super(text);
    }

    @Override
    public int getColorId() {
        return R.color.info_msg;
    }

    @Override
    protected String className() {
        return InfoMsg.class.getSimpleName();
    }
}
