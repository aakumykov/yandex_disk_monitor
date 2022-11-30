package com.github.aakumykov.yandex_disk_monitor.other;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

import com.github.aakumykov.yandex_disk_monitor.interfaces.TextMessage;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;

public class SimpleTextMessage implements TextMessage {

    private final int mStringRes;
    @Nullable private final String mString;
    private final Object[] mFormatArguments;


    public SimpleTextMessage(@StringRes int stringRes) {
        mStringRes = stringRes;
        mString = null;
        mFormatArguments = null;
    }

    public SimpleTextMessage(@Nullable String string) {
        mStringRes = 0;
        mString = string;
        mFormatArguments = null;
    }

    public SimpleTextMessage(Throwable throwable) {
        this(ExceptionUtils.getErrorMessage(throwable));
    }

    public SimpleTextMessage(@StringRes int stringRes, Object... formatArguments) {
        mStringRes = stringRes;
        mString = null;
        mFormatArguments = formatArguments;
    }


    @Override
    public String getText(@NonNull Context context) {

        if (null != mFormatArguments && mStringRes > 0)
            return context.getResources().getString(mStringRes, mFormatArguments);
        else if (mStringRes > 0)
            return context.getResources().getString(mStringRes);
        else if (null != mString)
            return mString;
        else
            throw new IllegalStateException("Неверная инициалиизация полей.");
    }
}
