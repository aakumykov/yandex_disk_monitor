package com.github.aakumykov.yandex_disk_monitor.utils;

import android.content.Intent;

import androidx.annotation.NonNull;

public class IntentUtils {

    public static boolean actionEquals(@NonNull Intent intent, final String probedAction) {
        final String action = intent.getAction();
        if (null == action)
            return false;
        return action.equals(probedAction);
    }
}
