package com.github.aakumykov.yandex_disk_monitor.config;

import com.github.aakumykov.yandex_disk_monitor.enums.SortingMode;

public final class ListSortingConfig {
    private ListSortingConfig() {}
    public static final SortingMode DEFAULT_SORTING_MODE = SortingMode.BY_FILE_CREATION_TIME_FROM_OLD_TO_NEW;
}
