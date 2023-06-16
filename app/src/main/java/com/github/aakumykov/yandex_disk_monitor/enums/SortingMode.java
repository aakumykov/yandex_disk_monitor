package com.github.aakumykov.yandex_disk_monitor.enums;

import com.github.aakumykov.yandex_disk_monitor.utils.EnumUtils;

public enum SortingMode {

    BY_FILE_CREATION_TIME_FROM_NEW_TO_OLD,
    BY_FILE_CREATION_TIME_FROM_OLD_TO_NEW,
    BY_FILE_NAME_DIRECT,
    BY_FILE_NAME_REVERSE;

    public static SortingMode invert(SortingMode sortingMode) {
        switch (sortingMode) {
            case BY_FILE_NAME_DIRECT:
                return BY_FILE_NAME_REVERSE;
            case BY_FILE_NAME_REVERSE:
                return BY_FILE_NAME_DIRECT;
            case BY_FILE_CREATION_TIME_FROM_NEW_TO_OLD:
                return BY_FILE_CREATION_TIME_FROM_OLD_TO_NEW;
            case BY_FILE_CREATION_TIME_FROM_OLD_TO_NEW:
                return BY_FILE_CREATION_TIME_FROM_NEW_TO_OLD;
            default:
                throw EnumUtils.unknownValueException(sortingMode);
        }
    }
}
