package com.github.aakumykov.yandex_disk_monitor.basics.page_view_state;

import android.content.Context;

import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

public class ProgressPageState extends PageState {

    @StringRes private final int mMessageRes;
    @Nullable private final String mMessageArgument;

    public ProgressPageState(int messageRes) {
        super(Mode.PROGRESS);
        mMessageRes = messageRes;
        mMessageArgument = null;
    }

    public ProgressPageState(int messageResource, @Nullable String messageArgument) {
        super(Mode.PROGRESS);
        mMessageRes = messageResource;
        mMessageArgument = messageArgument;
    }

    public String getMessage(Context context) {
        /*return (null == mMessageArgument) ?
                context.getString(mMessageRes) :
                context.getString(mMessageRes, mMessageArgument);*/
        if (null == mMessageArgument)
            return context.getString(mMessageRes);
        else
            return context.getString(mMessageRes, mMessageArgument);
    }
}
