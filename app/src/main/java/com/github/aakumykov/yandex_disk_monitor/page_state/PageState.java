package com.github.aakumykov.yandex_disk_monitor.page_state;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;

import com.github.aakumykov.yandex_disk_monitor.enums.OpState;
import com.github.aakumykov.yandex_disk_monitor.interfaces.TextMessage;
import com.github.aakumykov.yandex_disk_monitor.other.SimpleTextMessage;

public abstract class PageState {

    private final OpState mMode;

    protected PageState(OpState mode) {
        mMode = mode;
    }

    public OpState getMode() {
        return mMode;
    }


    public static class Busy extends PageState {

        @StringRes
        private final int mMessage;

        public Busy(@StringRes int message) {
            super(OpState.BUSY);
            mMessage = message;
        }

        public int getMessage() {
            return mMessage;
        }
    }

    public static class Success extends PageState {
        public Success() {
            super(OpState.SUCCESS);
        }
    }

    public static class Error extends PageState {

        private final TextMessage mErrorMsg;

        public Error(@NonNull String errorMsg) {
            super(OpState.ERROR);
            mErrorMsg = new SimpleTextMessage(errorMsg);
        }

        public Error(@StringRes int errorMsg) {
            super(OpState.ERROR);
            mErrorMsg = new SimpleTextMessage(errorMsg);
        }

        public String getErrorMsg(@NonNull Context context) {
            return mErrorMsg.getText(context);
        }
    }
}
