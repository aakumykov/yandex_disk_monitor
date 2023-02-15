package com.github.aakumykov.yandex_disk_monitor.view_controllers;

import android.content.Context;
import android.widget.Toast;

import androidx.annotation.CallSuper;
import androidx.annotation.StringRes;

import com.github.aakumykov.yandex_disk_monitor.interfaces.TextMessage;

public abstract class DisplayController {

    private Context mContext;

    public DisplayController(Context context) {
        mContext = context;
    }

    @CallSuper
    public void release() {
        mContext = null;
    }


    protected String getString(@StringRes int strRes) {
        return mContext.getResources().getString(strRes);
    }

    protected String getString(@StringRes int strRes, TextMessage textMessage) {
        return mContext.getResources().getString(strRes, textMessage.getText(mContext));
    }

    protected String getString(@StringRes int strRes, Object... formatArguments) {
        return mContext.getResources().getString(strRes, formatArguments);
    }


    protected void showToast(String text) {
        Toast.makeText(mContext, text, Toast.LENGTH_SHORT).show();
    }
}
