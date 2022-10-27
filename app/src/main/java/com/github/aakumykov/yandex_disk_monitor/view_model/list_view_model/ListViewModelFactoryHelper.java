package com.github.aakumykov.yandex_disk_monitor.view_model.list_view_model;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.preference.PreferenceManager;
import androidx.work.WorkManager;

import com.github.aakumykov.yandex_disk_monitor.SharedPrefsTimeRepository;
import com.github.aakumykov.yandex_disk_monitor.app_preferences.AppPreferences;
import com.github.aakumykov.yandex_disk_monitor.app_preferences.SharedAppPreferences;
import com.github.aakumykov.yandex_disk_monitor.cloud_adapters.yandex_disk.YandexDiskCloudAdapter;
import com.github.aakumykov.yandex_disk_monitor.config.CacheConfig;
import com.github.aakumykov.yandex_disk_monitor.download_managers.DownloadLinkLoadingStarter;
import com.github.aakumykov.yandex_disk_monitor.download_managers.DownloadLinkManager;
import com.github.aakumykov.yandex_disk_monitor.download_managers.ImageDownloadManager;
import com.github.aakumykov.yandex_disk_monitor.download_managers.PreviewDownloadManager;
import com.github.aakumykov.yandex_disk_monitor.download_managers.PreviewDownloadStarter;
import com.github.aakumykov.yandex_disk_monitor.interfaces.TimeRepository;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.repository.file_repository.ImageFileRepository;
import com.github.aakumykov.yandex_disk_monitor.repository.file_repository.PreviewFileRepository;
import com.github.aakumykov.yandex_disk_monitor.tools.UpdatesFetcher;
import com.gitlab.aakumykov.rx_file_downloader.RxFileDownloader;

import java.io.File;

public class ListViewModelFactoryHelper {

    public static ListViewModelFactory create(Context context) {

        RxFileDownloader rxFileDownloader = RxFileDownloader.createDefault();

        File previewDir = new File(context.getCacheDir(), CacheConfig.PREVIEW_DIR_NAME);
        File imagesDir = new File(context.getCacheDir(), CacheConfig.IMAGE_DIR_NAME);

        PreviewFileRepository previewFileRepository = PreviewFileRepository.getInstance(previewDir);
        ImageFileRepository imageFileRepository = new ImageFileRepository(imagesDir);

        CloudItemRepository cloudItemRepository = CloudItemRepository.getInstance(context);

        YandexDiskCloudAdapter yandexDiskCloudAdapter = new YandexDiskCloudAdapter();

        PreviewDownloadManager previewDownloadManager = new PreviewDownloadManager(cloudItemRepository, previewFileRepository, rxFileDownloader);
        DownloadLinkManager downloadLinkManager = new DownloadLinkManager(yandexDiskCloudAdapter, cloudItemRepository);
        ImageDownloadManager imageDownloadManager = new ImageDownloadManager(cloudItemRepository, imageFileRepository, rxFileDownloader);

        SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(context);

        AppPreferences appPreferences = new SharedAppPreferences(context.getResources(), sharedPreferences);

        UpdatesFetcher updatesFetcher = new UpdatesFetcher(
                appPreferences,
                cloudItemRepository,
                yandexDiskCloudAdapter);

        TimeRepository timeRepository = SharedPrefsTimeRepository.getInstance(context);

        WorkManager workManager = WorkManager.getInstance(context);
        PreviewDownloadStarter previewDownloadStarter = new PreviewDownloadStarter(workManager);

        DownloadLinkLoadingStarter downloadLinkLoadingStarter = new DownloadLinkLoadingStarter(workManager);

        return new ListViewModelFactory(
                cloudItemRepository,
                previewDownloadManager,
                downloadLinkManager,
                imageDownloadManager,
                updatesFetcher,
                timeRepository,
                appPreferences,
                previewDownloadStarter,
                downloadLinkLoadingStarter
        );
    }
}
