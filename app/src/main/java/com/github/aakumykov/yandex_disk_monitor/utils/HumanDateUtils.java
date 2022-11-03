package com.github.aakumykov.yandex_disk_monitor.utils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class HumanDateUtils {

    public static String currentTime() {
        return formatTime(new Date().getTime());
    }

    public static String formatTime(final long timestamp) {
        return new SimpleDateFormat("HH:mm:ss", Locale.getDefault())
                .format(timestamp);
    }

    public static String formatTime(final long timestamp, final String format) {
        return new SimpleDateFormat(format, Locale.getDefault())
                .format(timestamp);
    }
}
