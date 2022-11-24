package com.github.aakumykov.yandex_disk_monitor.dagger2.modules;

import com.github.aakumykov.yandex_disk_monitor.app_preferences.AppPreferences;
import com.github.aakumykov.yandex_disk_monitor.dagger2.annotations.AppScope;
import com.github.aakumykov.yandex_disk_monitor.data_sources.SoundRemoteDataSource;
import com.gitlab.aakumykov.yandex_disk_file_uploader.YandexDiskFileUploader;
import com.gitlab.aakumykov.yandex_disk_utils.file_downloader.YandexDiskFileDownloader;

import dagger.Module;
import dagger.Provides;

@Module
public class DataSourcesModule {

    @AppScope
    @Provides
    SoundRemoteDataSource provideRemoteSoundDataSource(AppPreferences appPreferences,
                                                       YandexDiskFileUploader yandexDiskFileUploader,
                                                       YandexDiskFileDownloader yandexDiskFileDownloader) {
        return new SoundRemoteDataSource(appPreferences,
                yandexDiskFileUploader, yandexDiskFileDownloader);
    }
}
