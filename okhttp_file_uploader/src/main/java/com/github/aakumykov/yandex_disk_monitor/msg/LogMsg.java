package com.github.aakumykov.yandex_disk_monitor.msg;

import androidx.annotation.ColorRes;
import androidx.annotation.NonNull;

public abstract class LogMsg {

    private final String mText;

    public LogMsg(String text) {
        mText = text;
    }

    public String getText() {
        return mText;
    }

    @ColorRes
    public abstract int getColorId();

    protected abstract String className();

    @NonNull @Override
    public String toString() {
        return className() + " { " + getText() + " }";
    }
}
