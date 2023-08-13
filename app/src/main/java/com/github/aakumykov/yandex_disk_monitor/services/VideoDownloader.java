package com.github.aakumykov.yandex_disk_monitor.services;

import androidx.annotation.NonNull;

public interface VideoDownloader {

    void startLoadingVideo(@NonNull String itemId) throws VideoDownloaderException;
    void stopLoadingVideo();
    void setProgressCallback(@NonNull ProgressCallback progressCallback);
    void unsetProgressCallback();
    void release();

    interface ProgressCallback {
        void onProgress(float percent, long loadedBytes, long totalBytes);
    }

    class VideoDownloaderException extends java.lang.Exception {
        public VideoDownloaderException(String errorMsg) {
            super(errorMsg);
        }
    }
}
