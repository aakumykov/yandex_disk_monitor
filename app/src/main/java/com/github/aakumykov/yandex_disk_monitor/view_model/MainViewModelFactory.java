package com.github.aakumykov.yandex_disk_monitor.view_model;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.github.aakumykov.yandex_disk_monitor.DownloadLinkManager;
import com.github.aakumykov.yandex_disk_monitor.ImageDownloadManager;
import com.github.aakumykov.yandex_disk_monitor.ItemRepository;
import com.github.aakumykov.yandex_disk_monitor.PreviewManager;
import com.github.aakumykov.yandex_disk_monitor.cloud_adapter.yandex_disk.YandexDiskAdapter;

public class MainViewModelFactory implements ViewModelProvider.Factory {

    private final YandexDiskAdapter mYandexDiskAdapter;
    private final ItemRepository mItemRepository;
    private final PreviewManager mPreviewManager;
    private final DownloadLinkManager mDownloadLinkManager;
    private final ImageDownloadManager mImageDownloadManager;

    public MainViewModelFactory(YandexDiskAdapter yandexDiskAdapter,
                                ItemRepository itemRepository,
                                PreviewManager previewManager,
                                DownloadLinkManager downloadLinkManager,
                                ImageDownloadManager imageDownloadManager
    ) {
        mYandexDiskAdapter = yandexDiskAdapter;
        mItemRepository = itemRepository;
        mPreviewManager = previewManager;
        mDownloadLinkManager = downloadLinkManager;
        mImageDownloadManager = imageDownloadManager;
    }

    @NonNull @Override
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        return (T) new MainViewModel(
                mYandexDiskAdapter,
                mItemRepository,
                mPreviewManager,
                mDownloadLinkManager,
                mImageDownloadManager
        );
    }
}
