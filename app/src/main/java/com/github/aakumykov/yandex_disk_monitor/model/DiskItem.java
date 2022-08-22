package com.github.aakumykov.yandex_disk_monitor.model;

public class DiskItem {

    private final String mTitle;

    public DiskItem(String title) {
        mTitle = title;
    }

    public String getTitle() {
        return mTitle;
    }
}
