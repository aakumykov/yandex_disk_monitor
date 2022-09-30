package com.github.aakumykov.yandex_disk_monitor.states.list.list_state;

import android.content.Context;

import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

public class BusyListState extends ListState {

    @StringRes private final int mMessageRes;
    @Nullable private final String mMessageArgument;

    public BusyListState(int messageRes) {
        super(Mode.PROGRESS);
        mMessageRes = messageRes;
        mMessageArgument = null;
    }

    public BusyListState(int messageResource, @Nullable String messageArgument) {
        super(Mode.PROGRESS);
        mMessageRes = messageResource;
        mMessageArgument = messageArgument;
    }

    public String getMessage(Context context) {
        return (null == mMessageArgument) ?
                context.getString(mMessageRes) :
                context.getString(mMessageRes, mMessageArgument);
    }
}
