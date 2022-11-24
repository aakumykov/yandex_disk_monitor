package com.github.aakumykov.yandex_disk_monitor.dagger2.modules;

import android.content.Context;

import com.github.aakumykov.yandex_disk_monitor.app_preferences.AppPreferences;
import com.github.aakumykov.yandex_disk_monitor.dagger2.annotations.AppScope;
import com.github.aakumykov.yandex_disk_monitor.data_sources.SoundLocalDataSource;
import com.github.aakumykov.yandex_disk_monitor.data_sources.SoundRemoteDataSource;
import com.gitlab.aakumykov.yandex_disk_utils.file_checker.YandexDiskFileChecker;
import com.gitlab.aakumykov.yandex_disk_utils.file_downloader.YandexDiskFileDownloader;
import com.gitlab.aakumykov.yandex_disk_utils.file_uploader.YandexDiskFileUploader;

import dagger.Module;
import dagger.Provides;

@Module
public class DataSourcesModule {

    @AppScope
    @Provides
    SoundRemoteDataSource provideRemoteSoundDataSource(AppPreferences appPreferences,
                                                       YandexDiskFileUploader yandexDiskFileUploader,
                                                       YandexDiskFileDownloader yandexDiskFileDownloader,
                                                       YandexDiskFileChecker yandexDiskFileChecker) {
        return new SoundRemoteDataSource(appPreferences,
                yandexDiskFileUploader, yandexDiskFileDownloader, yandexDiskFileChecker);
    }

    @AppScope
    @Provides
    SoundLocalDataSource provideSoundLocalDataSource(Context appContext) {
        return new SoundLocalDataSource(appContext);
    }
}
