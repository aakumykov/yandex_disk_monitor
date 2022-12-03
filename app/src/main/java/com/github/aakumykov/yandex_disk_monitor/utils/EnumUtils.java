package com.github.aakumykov.yandex_disk_monitor.utils;

public class EnumUtils {

    public static <T> void throwUnknownValue(T value) throws IllegalArgumentException {
        throw new UnknownValueException(value);
    }

    public static class UnknownValueException extends IllegalArgumentException {
        public <T> UnknownValueException(T value) {
            super("UNKNOWN ENUM VALUE: "+value);
        }
    }
}
