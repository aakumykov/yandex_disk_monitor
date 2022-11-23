package com.github.aakumykov.yandex_disk_monitor.config;

public final class ConcurrencyConfig {
    private ConcurrencyConfig() {}
    public static final int IMAGE_DOWNLOADING_PARALLELISM = 2;
    public static final int PREVIEW_DOWNLOADING_PARALLELISM = 2;
    public static final int DOWNLOAD_LINK_DOWNLOADING_PARALLELISM = 4;
    public static final int SOUND_INFO_FETCHING_PARALLELISM = 3;
}
