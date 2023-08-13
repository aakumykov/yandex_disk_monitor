package com.github.aakumykov.yandex_disk_monitor.services;

import androidx.annotation.NonNull;

import com.github.aakumykov.okhttp_file_downloader.FileDownloader;
import com.github.aakumykov.yandex_disk_monitor.data_sources.VideoLocalDataSource;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;

import javax.inject.Inject;
import javax.inject.Provider;

import io.reactivex.disposables.CompositeDisposable;

public class MyVideoDownloader implements VideoDownloader {

    private final FileDownloader mFileDownloader;
    private final VideoLocalDataSource mVideoLocalDataSource;
    private final CloudItemRepository mCloudItemRepository;
    private final CompositeDisposable mCompositeDisposable;

    @Inject
    public MyVideoDownloader(FileDownloader fileDownloader,
                             VideoLocalDataSource videoLocalDataSource,
                             CloudItemRepository cloudItemRepository,
                             @NonNull Provider<CompositeDisposable> compositeDisposableProvider
    ) {
        mFileDownloader = fileDownloader;
        mVideoLocalDataSource = videoLocalDataSource;
        mCloudItemRepository = cloudItemRepository;
        mCompositeDisposable = compositeDisposableProvider.get();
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
}
