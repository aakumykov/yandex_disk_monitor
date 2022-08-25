package com.github.aakumykov.yandex_disk_monitor.utils;

public class EnumUtils {

    public static <T> void throwUnknownValue(T value) throws IllegalArgumentException {
        throw new IllegalArgumentException("UNKNOWN ENUM VALUE: "+value);
    }
}
