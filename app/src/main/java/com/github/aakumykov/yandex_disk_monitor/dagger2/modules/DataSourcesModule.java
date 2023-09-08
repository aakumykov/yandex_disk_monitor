package com.github.aakumykov.yandex_disk_monitor.dagger2.modules;

import android.content.Context;

import com.github.aakumykov.yandex_disk_monitor.app_preferences.AppPreferences;
import com.github.aakumykov.yandex_disk_monitor.comment_player_new.SoundStateManager;
import com.github.aakumykov.yandex_disk_monitor.dagger2.annotations.AppScope;
import com.github.aakumykov.yandex_disk_monitor.data_sources.SoundLocalDataSource;
import com.github.aakumykov.yandex_disk_monitor.data_sources.SoundRemoteDataSource;
import com.github.aakumykov.yandex_disk_monitor.data_sources.VideoLocalDataSource;
import com.github.aakumykov.yandex_disk_monitor.file_data_source.SoundLocalDataSource2;
import com.github.aakumykov.yandex_disk_monitor.file_data_source.file_name_generator.SoundLocalFileNameGenerator;
import com.github.aakumykov.yandex_disk_monitor.file_data_source.file_name_generator.VideoLocalFileNameGenerator;
import com.github.aakumykov.yandex_disk_monitor.repository.room.SoundFileDAO;
import com.gitlab.aakumykov.yandex_disk_utils.file_checker.YandexDiskFileChecker;
import com.gitlab.aakumykov.yandex_disk_utils.file_downloader.YandexDiskFileDownloader;
import com.gitlab.aakumykov.yandex_disk_utils.file_uploader.YandexDiskFileUploader;

import java.io.File;

import javax.inject.Named;

import dagger.Module;
import dagger.Provides;

@Module
public class DataSourcesModule {

    @AppScope
    @Provides
    SoundStateManager provideSoundStateManager(SoundFileDAO soundFileDAO) {
        return new SoundStateManager(soundFileDAO);
    }

    @AppScope
    @Provides
    SoundRemoteDataSource provideRemoteSoundDataSource(AppPreferences appPreferences,
                                                       YandexDiskFileUploader yandexDiskFileUploader,
                                                       YandexDiskFileDownloader yandexDiskFileDownloader,
                                                       YandexDiskFileChecker yandexDiskFileChecker,
                                                       SoundStateManager soundStateManager) {
        return new SoundRemoteDataSource(appPreferences,
                yandexDiskFileChecker, yandexDiskFileDownloader, yandexDiskFileUploader,
                soundStateManager);
    }

    @AppScope
    @Provides
    SoundLocalDataSource provideSoundLocalDataSource(Context appContext) {
        return new SoundLocalDataSource(appContext);
    }

    @AppScope
    @Provides
    SoundLocalDataSource2 provideSoundLocalDataSource2(@Named("sound_dir") File soundCacheDir,
                                                       SoundLocalFileNameGenerator soundLocalFileNameGenerator) {
        return new SoundLocalDataSource2(soundCacheDir, soundLocalFileNameGenerator);
    }

    @AppScope
    @Provides
    VideoLocalDataSource provideVideoLocalDataSource(@Named("video_dir") File videoCacheDir,
                                                     VideoLocalFileNameGenerator videoLocalFileNameGenerator) {
        return new VideoLocalDataSource(videoCacheDir, videoLocalFileNameGenerator);
    }
}
