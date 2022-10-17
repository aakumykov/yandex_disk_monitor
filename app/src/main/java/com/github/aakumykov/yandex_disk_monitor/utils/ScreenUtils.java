package com.github.aakumykov.yandex_disk_monitor.utils;

import android.content.Context;
import android.content.res.Configuration;

public class ScreenUtils {
    public static boolean isPortraitMode(Context context) {
        return Configuration.ORIENTATION_PORTRAIT == context.getResources().getConfiguration().orientation;
    }
}
