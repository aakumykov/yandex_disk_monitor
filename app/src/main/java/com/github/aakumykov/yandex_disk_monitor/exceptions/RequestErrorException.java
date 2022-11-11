package com.github.aakumykov.yandex_disk_monitor.exceptions;

import androidx.annotation.Nullable;

public class RequestErrorException extends Exception {

    private final int mCode;
    private final String mMessage;

    public RequestErrorException(int code, String message) {
        mCode = code;
        mMessage = message;
    }

    @Nullable @Override
    public String getMessage() {
        return mCode + ": " + mMessage;
    }
}
