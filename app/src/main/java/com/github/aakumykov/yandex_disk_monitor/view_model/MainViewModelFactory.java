package com.github.aakumykov.yandex_disk_monitor.view_model;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.github.aakumykov.yandex_disk_monitor.cloud_adapters.CloudAdapter;
import com.github.aakumykov.yandex_disk_monitor.downloaders.DownloadLinkManager;
import com.github.aakumykov.yandex_disk_monitor.downloaders.ImageDownloadManager;
import com.github.aakumykov.yandex_disk_monitor.downloaders.PreviewDownloadManager;
import com.github.aakumykov.yandex_disk_monitor.future_data_module.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.use_case_like.UpdatesChecker;
import com.yandex.disk.rest.json.Resource;

public class MainViewModelFactory implements ViewModelProvider.Factory {

    private final CloudAdapter<Resource> mCloudAdapter;
    private final CloudItemRepository mCloudItemRepository;
    private final PreviewDownloadManager mPreviewDownloadManager;
    private final DownloadLinkManager mDownloadLinkManager;
    private final ImageDownloadManager mImageDownloadManager;
    private final UpdatesChecker mUpdatesChecker;

    public MainViewModelFactory(CloudAdapter<Resource> cloudAdapter,
                                CloudItemRepository cloudItemRepository,
                                PreviewDownloadManager previewDownloadManager,
                                DownloadLinkManager downloadLinkManager,
                                ImageDownloadManager imageDownloadManager,
                                UpdatesChecker updatesChecker
    ) {
        mCloudAdapter = cloudAdapter;
        mCloudItemRepository = cloudItemRepository;
        mPreviewDownloadManager = previewDownloadManager;
        mDownloadLinkManager = downloadLinkManager;
        mImageDownloadManager = imageDownloadManager;
        mUpdatesChecker = updatesChecker;
    }

    @NonNull @Override
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        return (T) new MainViewModel(
                mCloudAdapter,
                mCloudItemRepository,
                mPreviewDownloadManager,
                mDownloadLinkManager,
                mImageDownloadManager,
                mUpdatesChecker
        );
    }
}
