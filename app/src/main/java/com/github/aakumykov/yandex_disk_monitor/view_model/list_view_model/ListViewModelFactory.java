package com.github.aakumykov.yandex_disk_monitor.view_model.list_view_model;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.github.aakumykov.yandex_disk_monitor.app_preferences.AppPreferences;
import com.github.aakumykov.yandex_disk_monitor.download_managers.DownloadLinkLoadingStarter;
import com.github.aakumykov.yandex_disk_monitor.download_managers.ImageDownloadManager;
import com.github.aakumykov.yandex_disk_monitor.download_managers.ImageDownloadingStarter;
import com.github.aakumykov.yandex_disk_monitor.download_managers.PreviewDownloadStarter;
import com.github.aakumykov.yandex_disk_monitor.interfaces.TimeRepository;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.tools.UpdatesFetcher;

public class ListViewModelFactory implements ViewModelProvider.Factory {

    private final CloudItemRepository mCloudItemRepository;
    private final ImageDownloadManager mImageDownloadManager;
    private final UpdatesFetcher mUpdatesFetcher;
    private final TimeRepository mTimeRepository;
    private final AppPreferences mAppPreferences;
    private final PreviewDownloadStarter mPreviewDownloadStarter;
    private final DownloadLinkLoadingStarter mDownloadLinkLoadingStarter;
    private final ImageDownloadingStarter mImageDownloadingStarter;

    public ListViewModelFactory(CloudItemRepository cloudItemRepository,
                                ImageDownloadManager imageDownloadManager,
                                UpdatesFetcher updatesFetcher,
                                TimeRepository timeRepository,
                                AppPreferences appPreferences,
                                PreviewDownloadStarter previewDownloadStarter,
                                DownloadLinkLoadingStarter downloadLinkLoadingStarter,
                                ImageDownloadingStarter imageDownloadingStarter
    ) {
        mCloudItemRepository = cloudItemRepository;
        mImageDownloadManager = imageDownloadManager;
        mUpdatesFetcher = updatesFetcher;
        mTimeRepository = timeRepository;
        mAppPreferences = appPreferences;
        mPreviewDownloadStarter = previewDownloadStarter;
        mDownloadLinkLoadingStarter = downloadLinkLoadingStarter;
        mImageDownloadingStarter = imageDownloadingStarter;
    }

    @NonNull @Override
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        return (T) new ListViewModel(
                mCloudItemRepository,
                mImageDownloadManager,
                mUpdatesFetcher,
                mTimeRepository,
                mAppPreferences,
                mPreviewDownloadStarter,
                mDownloadLinkLoadingStarter,
                mImageDownloadingStarter
        );
    }
}
