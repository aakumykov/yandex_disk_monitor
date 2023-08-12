package com.github.aakumykov.yandex_disk_monitor.model;

public class DownloadProgress {

    public final long total;
    public final long loaded;
    public final float percent;

    public DownloadProgress(long totalBytes, long loadedBytes, float percent) {
        this.total = totalBytes;
        this.loaded = loadedBytes;
        this.percent = percent;
    }
}
