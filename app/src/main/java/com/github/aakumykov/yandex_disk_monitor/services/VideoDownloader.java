package com.github.aakumykov.yandex_disk_monitor.services;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public interface VideoDownloader {

    void startLoadingVideo(CloudItem cloudItem);
    void stopLoadingVideo(CloudItem cloudItem);
    void setProgressCallback(@NonNull ProgressCallback progressCallback);
    void unsetProgressCallback();
    void release();

    interface ProgressCallback {
        void onProgress(float percent, long loadedBytes, long totalBytes);
    }
}
