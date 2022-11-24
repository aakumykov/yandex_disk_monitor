package com.github.aakumykov.yandex_disk_monitor.view_models;

import com.github.aakumykov.yandex_disk_monitor.enums.SortingMode;

public class ListingParams {

    public final SortingMode sortingMode;
    public final int displayWindow;

    public ListingParams(SortingMode sortingMode, int displayWindow) {
        this.sortingMode = sortingMode;
        this.displayWindow = displayWindow;
    }
}
