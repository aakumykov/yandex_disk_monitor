package com.github.aakumykov.yandex_disk_monitor.config;

import com.github.aakumykov.yandex_disk_monitor.enums.ClientSortingMode;

public final class ListSortingConfig {
    private ListSortingConfig() {}
    public static final ClientSortingMode DEFAULT_SORTING_MODE = ClientSortingMode.BY_FILE_CREATION_TIME_FROM_NEW_TO_OLD;
}
