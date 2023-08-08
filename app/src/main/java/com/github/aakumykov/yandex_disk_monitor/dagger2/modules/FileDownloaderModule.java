package com.github.aakumykov.yandex_disk_monitor.dagger2.modules;

import com.github.aakumykov.okhttp_file_downloader.FileDownloader;
import com.github.aakumykov.okhttp_file_downloader.OkHttpFileDownloader;

import dagger.Module;
import dagger.Provides;

@Module
public class FileDownloaderModule {

    @Provides
    FileDownloader provideFileDownloader() {
        return new OkHttpFileDownloader();
    }
}
