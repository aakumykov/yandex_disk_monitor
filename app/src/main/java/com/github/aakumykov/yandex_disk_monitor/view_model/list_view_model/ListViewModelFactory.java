package com.github.aakumykov.yandex_disk_monitor.view_model.list_view_model;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.github.aakumykov.yandex_disk_monitor.app_preferences.AppPreferences;
import com.github.aakumykov.yandex_disk_monitor.download_managers.DownloadLinkLoadingStarter;
import com.github.aakumykov.yandex_disk_monitor.download_managers.DownloadLinkManager;
import com.github.aakumykov.yandex_disk_monitor.download_managers.ImageDownloadManager;
import com.github.aakumykov.yandex_disk_monitor.download_managers.PreviewDownloadManager;
import com.github.aakumykov.yandex_disk_monitor.download_managers.PreviewDownloadStarter;
import com.github.aakumykov.yandex_disk_monitor.interfaces.TimeRepository;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.tools.UpdatesFetcher;

public class ListViewModelFactory implements ViewModelProvider.Factory {

    private final CloudItemRepository mCloudItemRepository;
    private final PreviewDownloadManager mPreviewDownloadManager;
    private final DownloadLinkManager mDownloadLinkManager;
    private final ImageDownloadManager mImageDownloadManager;
    private final UpdatesFetcher mUpdatesFetcher;
    private final TimeRepository mTimeRepository;
    private final AppPreferences mAppPreferences;
    private final PreviewDownloadStarter mPreviewDownloadStarter;
    private final DownloadLinkLoadingStarter mDownloadLinkLoadingStarter;

    public ListViewModelFactory(CloudItemRepository cloudItemRepository,
                                PreviewDownloadManager previewDownloadManager,
                                DownloadLinkManager downloadLinkManager,
                                ImageDownloadManager imageDownloadManager,
                                UpdatesFetcher updatesFetcher,
                                TimeRepository timeRepository,
                                AppPreferences appPreferences,
                                PreviewDownloadStarter previewDownloadStarter,
                                DownloadLinkLoadingStarter downloadLinkLoadingStarter) {
        mCloudItemRepository = cloudItemRepository;
        mPreviewDownloadManager = previewDownloadManager;
        mDownloadLinkManager = downloadLinkManager;
        mImageDownloadManager = imageDownloadManager;
        mUpdatesFetcher = updatesFetcher;
        mTimeRepository = timeRepository;
        mAppPreferences = appPreferences;
        mPreviewDownloadStarter = previewDownloadStarter;
        mDownloadLinkLoadingStarter = downloadLinkLoadingStarter;
    }

    @NonNull @Override
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        return (T) new ListViewModel(
                mCloudItemRepository,
                mPreviewDownloadManager,
                mDownloadLinkManager,
                mImageDownloadManager,
                mUpdatesFetcher,
                mTimeRepository,
                mAppPreferences,
                mPreviewDownloadStarter,
                mDownloadLinkLoadingStarter
        );
    }
}
