package com.github.aakumykov.yandex_disk_monitor.dagger2.modules;

import com.github.aakumykov.okhttp_file_downloader.FileDownloader;
import com.github.aakumykov.yandex_disk_monitor.dagger2.annotations.AppScope;
import com.github.aakumykov.yandex_disk_monitor.data_sources.VideoLocalDataSource;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.services.MyVideoDownloader;
import com.github.aakumykov.yandex_disk_monitor.services.VideoDownloader;

import javax.inject.Provider;

import dagger.Module;
import dagger.Provides;
import io.reactivex.disposables.CompositeDisposable;

@Module
public class VideoDownloaderModule {

    @Provides
    @AppScope
    VideoDownloader provideVideoDownloader(FileDownloader fileDownloader,
                                           VideoLocalDataSource videoLocalDataSource,
                                           CloudItemRepository cloudItemRepository,
                                           Provider<CompositeDisposable> compositeDisposableProvider) {
        return new MyVideoDownloader(fileDownloader,videoLocalDataSource,cloudItemRepository, compositeDisposableProvider);
    }
}
