package com.github.aakumykov.yandex_disk_monitor.utils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MyDateUtils {
    public static String currentTime() {
        return new SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(new Date());
    }
}
