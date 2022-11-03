package com.github.aakumykov.yandex_disk_monitor.utils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class HumanDateUtils {

    public static String currentTime() {
        return formatTimeHMS(new Date().getTime());
    }

    public static String formatTimeHMS(final long timestamp) {
        return formatTime(timestamp, "HH:mm:ss");
    }

    public static String formatTime(final long timestamp, final String format) {
        return new SimpleDateFormat(format, Locale.getDefault())
                .format(timestamp);
    }
}
