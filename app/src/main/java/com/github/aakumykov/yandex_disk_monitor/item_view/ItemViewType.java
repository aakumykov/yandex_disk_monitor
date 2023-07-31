package com.github.aakumykov.yandex_disk_monitor.item_view;

public enum ItemViewType {

    UNKNOWN,

    NOTHING,
    NO_PREVIEW,
    NO_DOWNLOAD_LINK,

    PREVIEW_ERROR,
    DOWNLOAD_LINK_ERROR,
    PREVIEW_AND_DOWNLOAD_LINK_ERROR,

    IMAGE_IDLE,
    IMAGE_SUCCESS,
    IMAGE_BUSY,
    IMAGE_ERROR,

    VIDEO_IDLE,
    VIDEO_SUCCESS,
    VIDEO_BUSY,
    VIDEO_ERROR,

    PANO_SUCCESS,
    PANO_BUSY,
    PANO_ERROR,
}
