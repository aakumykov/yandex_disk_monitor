package com.github.aakumykov.yandex_disk_monitor.view_model.list_view_model;

import android.content.Context;

import androidx.preference.PreferenceManager;
import androidx.work.WorkManager;

import com.github.aakumykov.yandex_disk_monitor.SharedPrefsTimeRepository;
import com.github.aakumykov.yandex_disk_monitor.app_preferences.AppPreferences;
import com.github.aakumykov.yandex_disk_monitor.app_preferences.SharedAppPreferences;
import com.github.aakumykov.yandex_disk_monitor.cloud_adapters.yandex_disk.YandexDiskCloudAdapter;
import com.github.aakumykov.yandex_disk_monitor.download_starters.DownloadLinkLoadingStarter;
import com.github.aakumykov.yandex_disk_monitor.download_starters.ImageDownloadingStarter;
import com.github.aakumykov.yandex_disk_monitor.download_starters.PreviewDownloadStarter;
import com.github.aakumykov.yandex_disk_monitor.interfaces.TimeRepository;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.tools.UpdatesFetcher;

public class ListViewModelFactoryHelper {

    public static ListViewModelFactory create(Context context) {

        CloudItemRepository cloudItemRepository = CloudItemRepository.getInstance(context);
        YandexDiskCloudAdapter yandexDiskCloudAdapter = new YandexDiskCloudAdapter();
        AppPreferences appPreferences = new SharedAppPreferences(context.getResources(), PreferenceManager.getDefaultSharedPreferences(context));

        UpdatesFetcher updatesFetcher = new UpdatesFetcher(
                appPreferences,
                cloudItemRepository,
                yandexDiskCloudAdapter);

        TimeRepository timeRepository = SharedPrefsTimeRepository.getInstance(context);

        WorkManager workManager = WorkManager.getInstance(context);

        PreviewDownloadStarter previewDownloadStarter = new PreviewDownloadStarter(workManager);
        DownloadLinkLoadingStarter downloadLinkLoadingStarter = new DownloadLinkLoadingStarter(workManager);
        ImageDownloadingStarter imageDownloadingStarter = new ImageDownloadingStarter(workManager);

        return new ListViewModelFactory(
                cloudItemRepository,
                updatesFetcher,
                timeRepository,
                appPreferences,
                previewDownloadStarter,
                downloadLinkLoadingStarter,
                imageDownloadingStarter
        );
    }
}
