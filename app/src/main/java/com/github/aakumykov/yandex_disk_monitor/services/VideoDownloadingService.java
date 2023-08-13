package com.github.aakumykov.yandex_disk_monitor.services;

import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.IBinder;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.github.aakumykov.yandex_disk_monitor.App;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public class VideoDownloadingService extends Service implements VideoDownloader {

    VideoDownloader mVideoDownloader;

    public static Intent intent(Context context) {
        return new Intent(context, VideoDownloadingService.class);
    }

    public static VideoDownloader getFromBinder(IBinder binder) {
        if (!(binder instanceof Binder))
            throw new IllegalArgumentException("Binder argument is not an instance of inner static Binder class.");
        return ((Binder) binder).getVideoDownloader();
    }

    @Override
    public void onCreate() {
        super.onCreate();
//        App.getAppComponentStatic().injectVideoDownloadingService(this);
        mVideoDownloader = App.getAppComponentStatic().getVideoDownloader();
    }

    @Nullable @Override
    public IBinder onBind(Intent intent) {
        return new Binder(this);
    }

    @Override
    public boolean onUnbind(Intent intent) {
        return true;
    }

    @Override
    public void onRebind(Intent intent) {
        super.onRebind(intent);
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

    public static class Binder extends android.os.Binder {
        private VideoDownloadingService mService;

        public Binder(VideoDownloadingService service) {
            mService = service;
        }

        public VideoDownloader getVideoDownloader() {
            return mService;
        }

        public void release() {
            mService = null;
        }
    }
}
