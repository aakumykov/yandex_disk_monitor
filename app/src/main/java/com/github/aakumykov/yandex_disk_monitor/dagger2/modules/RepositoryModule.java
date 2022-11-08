package com.github.aakumykov.yandex_disk_monitor.dagger2.modules;

import android.content.Context;

import com.github.aakumykov.yandex_disk_monitor.SharedPrefsTimeRepository;
import com.github.aakumykov.yandex_disk_monitor.dagger2.annotations.AppScope;
import com.github.aakumykov.yandex_disk_monitor.interfaces.TimeRepository;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.ListingRepository;
import com.github.aakumykov.yandex_disk_monitor.repository.room.AllItemsDAO;

import dagger.Module;
import dagger.Provides;

@Module
public class RepositoryModule {

    @AppScope
    @Provides
    CloudItemRepository provideCloudItemRepository(Context appContext) {
        return CloudItemRepository.getInstance(appContext);
    }

    // TODO: сузить область видимости...
    @AppScope
    @Provides
    ListingRepository provideListingRepository(AllItemsDAO allItemsDAO) {
        return ListingRepository.getInstance(allItemsDAO);
    }


    @AppScope
    @Provides
    TimeRepository provideTimeRepository(Context appContext) {
        return SharedPrefsTimeRepository.getInstance(appContext);
    }
}
