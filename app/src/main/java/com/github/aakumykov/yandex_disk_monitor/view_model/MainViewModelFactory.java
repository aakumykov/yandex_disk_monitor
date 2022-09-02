package com.github.aakumykov.yandex_disk_monitor.view_model;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.github.aakumykov.yandex_disk_monitor.cloud_adapter.yandex_disk.YandexDiskAdapter;
import com.github.aakumykov.yandex_disk_monitor.file_repository.FileRepository;
import com.github.aakumykov.yandex_disk_monitor.retrofit_rx_file_downloader.RetrofitRxFileDownloader;
import com.github.aakumykov.yandex_disk_monitor.room.dao.CloudItemsDAO;

public class MainViewModelFactory implements ViewModelProvider.Factory {

    private final YandexDiskAdapter mYandexDiskAdapter;
    private final CloudItemsDAO mCloudItemsDAO;
    private final RetrofitRxFileDownloader mRxFileDownloader;
    private final FileRepository mPreviewRepository;

    public MainViewModelFactory(YandexDiskAdapter yandexDiskAdapter,
                                CloudItemsDAO cloudItemsDAO,
                                RetrofitRxFileDownloader rxFileDownloader,
                                FileRepository previewRepository) {
        mYandexDiskAdapter = yandexDiskAdapter;
        mCloudItemsDAO = cloudItemsDAO;
        mRxFileDownloader = rxFileDownloader;
        mPreviewRepository = previewRepository;
    }

    @NonNull @Override
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        return (T) new MainViewModel(mYandexDiskAdapter, mCloudItemsDAO, mRxFileDownloader, mPreviewRepository);
    }
}
