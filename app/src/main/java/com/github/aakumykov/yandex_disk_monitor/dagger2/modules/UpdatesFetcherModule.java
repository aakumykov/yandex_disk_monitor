package com.github.aakumykov.yandex_disk_monitor.dagger2.modules;

import com.github.aakumykov.yandex_disk_monitor.app_preferences.AppPreferences;
import com.github.aakumykov.yandex_disk_monitor.cloud_adapters.yandex_disk.YandexDiskCloudAdapter;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.tools.UpdatesFetcher;

import dagger.Module;
import dagger.Provides;

@Module
public class UpdatesFetcherModule {

    @Provides
    UpdatesFetcher provideUpdatesFetcher(AppPreferences appPreferences,
                                         CloudItemRepository cloudItemRepository,
                                         YandexDiskCloudAdapter yandexDiskCloudAdapter) {
        return new UpdatesFetcher(appPreferences, cloudItemRepository, yandexDiskCloudAdapter);
    }
}
