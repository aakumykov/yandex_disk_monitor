package com.github.aakumykov.yandex_disk_monitor.view_model.main;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import androidx.work.WorkManager;

import com.github.aakumykov.yandex_disk_monitor.cloud_adapters.CloudAdapter;
import com.github.aakumykov.yandex_disk_monitor.downloaders.DownloadLinkManager;
import com.github.aakumykov.yandex_disk_monitor.downloaders.ImageDownloadManager;
import com.github.aakumykov.yandex_disk_monitor.downloaders.PreviewDownloadManager;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.tools.UpdatesFetcher;
import com.yandex.disk.rest.json.Resource;

import java.util.UUID;

public class ListViewModelFactory implements ViewModelProvider.Factory {

    private final UUID mUpdatesCheckWorkerId;
    private final CloudAdapter<Resource> mCloudAdapter;
    private final CloudItemRepository mCloudItemRepository;
    private final PreviewDownloadManager mPreviewDownloadManager;
    private final DownloadLinkManager mDownloadLinkManager;
    private final ImageDownloadManager mImageDownloadManager;
    private final UpdatesFetcher mUpdatesFetcher;
    private final WorkManager mWorkManager;

    public ListViewModelFactory(@Nullable UUID updatesCheckWorkerId,
                                CloudAdapter<Resource> cloudAdapter,
                                CloudItemRepository cloudItemRepository,
                                PreviewDownloadManager previewDownloadManager,
                                DownloadLinkManager downloadLinkManager,
                                ImageDownloadManager imageDownloadManager,
                                UpdatesFetcher updatesFetcher,
                                WorkManager workManager
    ) {
        mUpdatesCheckWorkerId = updatesCheckWorkerId;
        mCloudAdapter = cloudAdapter;
        mCloudItemRepository = cloudItemRepository;
        mPreviewDownloadManager = previewDownloadManager;
        mDownloadLinkManager = downloadLinkManager;
        mImageDownloadManager = imageDownloadManager;
        mUpdatesFetcher = updatesFetcher;
        mWorkManager = workManager;
    }

    @NonNull @Override
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        return (T) new ListViewModel(
                mUpdatesCheckWorkerId,
                mCloudAdapter,
                mCloudItemRepository,
                mPreviewDownloadManager,
                mDownloadLinkManager,
                mImageDownloadManager,
                mUpdatesFetcher,
                mWorkManager
        );
    }
}
