package com.github.aakumykov.yandex_disk_monitor.dagger2.modules;

import com.github.aakumykov.yandex_disk_monitor.cloud_adapters.yandex_disk.YandexDiskCloudAdapter;

import dagger.Module;
import dagger.Provides;

@Module
public class CloudAdaptersModule {

    @Provides
    YandexDiskCloudAdapter provideYandexDiskCloudAdapter() {
        return new YandexDiskCloudAdapter();
    }

    /*@Provides
    YandexDiskClient provideYandexDiskClient() {
        return new YandexDiskClient();
    }*/
}
