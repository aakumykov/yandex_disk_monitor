package com.github.aakumykov.yandex_disk_monitor.dagger2.modules;

import android.content.Context;

import com.github.aakumykov.yandex_disk_monitor.SharedPrefsTimeRepository;
import com.github.aakumykov.yandex_disk_monitor.dagger2.annotations.AppScope;
import com.github.aakumykov.yandex_disk_monitor.interfaces.TimeRepository;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.ListingRepository;
import com.github.aakumykov.yandex_disk_monitor.repository.file_repository.ImageFileRepository;
import com.github.aakumykov.yandex_disk_monitor.repository.room.AllItemsDAO;
import com.github.aakumykov.yandex_disk_monitor.tools.UpdatesFetcher;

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
    ListingRepository provideListingRepository(AllItemsDAO allItemsDAO, UpdatesFetcher updatesFetcher) {
        return ListingRepository.getInstance(allItemsDAO, updatesFetcher);
    }

    @AppScope
    @Provides
    TimeRepository provideTimeRepository(Context appContext) {
        return SharedPrefsTimeRepository.getInstance(appContext);
    }


    // FIXME: на уровне Dagger то не синглтон, а на уровне класса синглтон?
    @Provides
    ImageFileRepository provideImageFileRepository(Context appContext) {
        return ImageFileRepository.getInstance(appContext);
    }
}
