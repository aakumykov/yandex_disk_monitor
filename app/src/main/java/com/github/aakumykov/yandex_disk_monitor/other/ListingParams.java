package com.github.aakumykov.yandex_disk_monitor.other;

import com.github.aakumykov.yandex_disk_monitor.enums.ClientSortingMode;

public class ListingParams {

    public final ClientSortingMode sortingMode;
    public final int displayWindow;

    public ListingParams(ClientSortingMode sortingMode, int displayWindow) {
        this.sortingMode = sortingMode;
        this.displayWindow = displayWindow;
    }
}
