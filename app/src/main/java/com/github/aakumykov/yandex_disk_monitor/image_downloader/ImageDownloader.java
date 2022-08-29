package com.github.aakumykov.yandex_disk_monitor.image_downloader;

import java.io.File;
import java.util.concurrent.Callable;

import io.reactivex.Single;

public class ImageDownloader {

    public static Single<File> loadImage(String downloadURL) {
        return Single.fromCallable(new Callable<File>() {
            @Override
            public File call() throws Exception {
                return File.createTempFile("","");
            }
        });
    }
}
