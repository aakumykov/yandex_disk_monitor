package com.github.aakumykov.yandex_disk_monitor.services;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.github.aakumykov.yandex_disk_monitor.App;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

import javax.inject.Inject;

public class VideoDownloadingService extends Service implements VideoDownloader {

    @Inject
    private VideoDownloader mVideoDownloader;

    @Override
    public void onCreate() {
        super.onCreate();
        App.getAppComponentStatic().injectVideoDownloadingService(this);
    }

    @Nullable @Override
    public IBinder onBind(Intent intent) {
        return new Binder();
    }

    @Override
    public void startLoadingVideo(CloudItem cloudItem) {

    }

    @Override
    public void stopLoadingVideo(CloudItem cloudItem) {

    }

    @Override
    public void setProgressCallback(@NonNull ProgressCallback progressCallback) {

    }

    @Override
    public void unsetProgressCallback() {

    }

    @Override
    public void release() {

    }

    private class Binder extends android.os.Binder {
        public VideoDownloader getVideoDownloader() {
            return VideoDownloadingService.this;
        }
    }
}
