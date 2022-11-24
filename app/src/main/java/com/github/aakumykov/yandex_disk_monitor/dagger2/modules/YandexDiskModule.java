package com.github.aakumykov.yandex_disk_monitor.dagger2.modules;

import com.gitlab.aakumykov.yandex_disk_utils.file_checker.YandexDiskFileChecker;
import com.gitlab.aakumykov.yandex_disk_utils.file_downloader.YandexDiskFileDownloader;
import com.gitlab.aakumykov.yandex_disk_utils.file_uploader.YandexDiskFileUploader;

import dagger.Module;
import dagger.Provides;

@Module
public class YandexDiskModule {

    @Provides
    YandexDiskFileUploader provideYandexDiskFileUploader() {
        return new YandexDiskFileUploader();
    }

    @Provides
    YandexDiskFileDownloader provideYandexDiskFileDownloader() {
        return new YandexDiskFileDownloader();
    }

    @Provides
    YandexDiskFileChecker provideYandexDiskFileChecker() {
        return new YandexDiskFileChecker();
    }
}
