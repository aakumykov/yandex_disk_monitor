package com.github.aakumykov.yandex_disk_monitor.view_model;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.github.aakumykov.yandex_disk_monitor.adapter.yandex_disk.YandexDiskAdapter;
import com.github.aakumykov.yandex_disk_monitor.downloaders.DownloadLinkManager;
import com.github.aakumykov.yandex_disk_monitor.downloaders.ImageDownloadManager;
import com.github.aakumykov.yandex_disk_monitor.downloaders.PreviewDownloadManager;
import com.github.aakumykov.yandex_disk_monitor.repositories.CloudItemRepository;

public class MainViewModelFactory implements ViewModelProvider.Factory {

    private final YandexDiskAdapter mYandexDiskAdapter;
    private final CloudItemRepository mCloudItemRepository;
    private final PreviewDownloadManager mPreviewDownloadManager;
    private final DownloadLinkManager mDownloadLinkManager;
    private final ImageDownloadManager mImageDownloadManager;

    public MainViewModelFactory(YandexDiskAdapter yandexDiskAdapter,
                                CloudItemRepository cloudItemRepository,
                                PreviewDownloadManager previewDownloadManager,
                                DownloadLinkManager downloadLinkManager,
                                ImageDownloadManager imageDownloadManager
    ) {
        mYandexDiskAdapter = yandexDiskAdapter;
        mCloudItemRepository = cloudItemRepository;
        mPreviewDownloadManager = previewDownloadManager;
        mDownloadLinkManager = downloadLinkManager;
        mImageDownloadManager = imageDownloadManager;
    }

    @NonNull @Override
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        return (T) new MainViewModel(
                mYandexDiskAdapter,
                mCloudItemRepository,
                mPreviewDownloadManager,
                mDownloadLinkManager,
                mImageDownloadManager
        );
    }
}
