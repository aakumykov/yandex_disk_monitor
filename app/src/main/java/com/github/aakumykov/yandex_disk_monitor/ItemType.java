package com.github.aakumykov.yandex_disk_monitor;

public enum ItemType {
    UNKNOWN,
    IMAGE,
    @Deprecated
    SPHERIC_IMAGE, // TODO: переименовать в PANORAMA
    VIDEO
}
