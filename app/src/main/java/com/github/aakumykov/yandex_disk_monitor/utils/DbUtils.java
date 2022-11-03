package com.github.aakumykov.yandex_disk_monitor.utils;

import com.github.aakumykov.yandex_disk_monitor.enums.SortingMode;

public class DbUtils {

    // FIXME: перенести в CloudAdapter
    public static String sortingMode2fieldName(SortingMode sortingMode) {
        switch (sortingMode) {
            case TIME_DIRECT:
            case TIME_REVERSE:
                return "ctime";

            case NAME_DIRECT:
            case NAME_REVERSE:
                return "name";

            default:
                EnumUtils.throwUnknownValue(sortingMode);
                return null;
        }
    }
}
