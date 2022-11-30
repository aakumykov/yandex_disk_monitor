package com.github.aakumykov.yandex_disk_monitor.config;

public final class ErrorCountConfig {
    private ErrorCountConfig() {}
    public static final int PREVIEW_ERROR_LIMIT = 2;
    public static final int DOWNLOAD_LINK_ERROR_LIMIT = 2;
    public static final int IMAGE_ERROR_LIMIT = 2;
    public static final int SOUND_ERROR_LIMIT = 2;
}
