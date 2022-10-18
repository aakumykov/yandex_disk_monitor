package com.github.aakumykov.yandex_disk_monitor.view_model.main;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.preference.PreferenceManager;

import com.github.aakumykov.yandex_disk_monitor.cloud_adapters.CloudAdapter;
import com.github.aakumykov.yandex_disk_monitor.cloud_adapters.yandex_disk.YandexDiskCloudAdapter;
import com.github.aakumykov.yandex_disk_monitor.config.CacheConfig;
import com.github.aakumykov.yandex_disk_monitor.downloaders.DownloadLinkManager;
import com.github.aakumykov.yandex_disk_monitor.downloaders.ImageDownloadManager;
import com.github.aakumykov.yandex_disk_monitor.downloaders.PreviewDownloadManager;
import com.github.aakumykov.yandex_disk_monitor.downloaders.retrofit_rx_file_downloader.RetrofitRxFileDownloader;
import com.github.aakumykov.yandex_disk_monitor.interfaces.TimeRepository;
import com.github.aakumykov.yandex_disk_monitor.other.RemoteSharePreferences;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.repository.file_repository.ImageFileRepository;
import com.github.aakumykov.yandex_disk_monitor.repository.file_repository.PreviewFileRepository;
import com.github.aakumykov.yandex_disk_monitor.tools.ResourceKeySupplier;
import com.github.aakumykov.yandex_disk_monitor.tools.UpdatesFetcher;
import com.github.aakumykov.yandex_disk_monitor.view_model.SharedPrefsTimeRepository;
import com.yandex.disk.rest.json.Resource;

import java.io.File;

public class ListViewModelFactoryHelper {

    public static ListViewModelFactory create(Context context) {

        CloudAdapter<Resource> cloudAdapter = new YandexDiskCloudAdapter();

        RetrofitRxFileDownloader rxFileDownloader = RetrofitRxFileDownloader.createDefault();

        File previewDir = new File(context.getCacheDir(), CacheConfig.PREVIEW_DIR_NAME);
        File imagesDir = new File(context.getCacheDir(), CacheConfig.IMAGE_DIR_NAME);

        PreviewFileRepository previewRepo = new PreviewFileRepository(previewDir);
        ImageFileRepository imageFileRepository = new ImageFileRepository(imagesDir);

        CloudItemRepository cloudItemRepository = CloudItemRepository.getInstance(context);

        PreviewDownloadManager previewDownloadManager = new PreviewDownloadManager(cloudItemRepository, previewRepo, rxFileDownloader);
        DownloadLinkManager downloadLinkManager = new DownloadLinkManager(cloudAdapter, cloudItemRepository);
        ImageDownloadManager imageDownloadManager = new ImageDownloadManager(cloudItemRepository, imageFileRepository, rxFileDownloader);

        YandexDiskCloudAdapter yandexDiskCloudAdapter = new YandexDiskCloudAdapter();

        ResourceKeySupplier resourceKeySupplier = RemoteSharePreferences.getInstance(context);

        UpdatesFetcher updatesFetcher = new UpdatesFetcher(
                resourceKeySupplier,
                cloudItemRepository,
                yandexDiskCloudAdapter);

        TimeRepository timeRepository = SharedPrefsTimeRepository.getInstance(context);

        SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(context);
        AppPreferences appPreferences = new SharedAppPreferences(context.getResources(), sharedPreferences);

        return new ListViewModelFactory(
                cloudAdapter,
                cloudItemRepository,
                previewDownloadManager,
                downloadLinkManager,
                imageDownloadManager,
                updatesFetcher,
                timeRepository,
                appPreferences
        );
    }
}
