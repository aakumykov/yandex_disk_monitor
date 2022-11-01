package com.github.aakumykov.yandex_disk_monitor.dagger2.modules;

import androidx.lifecycle.ViewModel;

import com.github.aakumykov.yandex_disk_monitor.app_preferences.AppPreferences;
import com.github.aakumykov.yandex_disk_monitor.cloud_adapters.yandex_disk.YandexDiskCloudAdapter;
import com.github.aakumykov.yandex_disk_monitor.dagger2.annotations.ViewModelKey;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.view_model.preparation.PreparationViewModel;

import dagger.Module;
import dagger.Provides;
import dagger.multibindings.IntoMap;

@Module
public class ViewModelsModule {

    @Provides
    @IntoMap
    @ViewModelKey(PreparationViewModel.class)
    ViewModel providePreparationViewModel(
            AppPreferences appPreferences,
            YandexDiskCloudAdapter yandexDiskCloudAdapter,
            CloudItemRepository cloudItemRepository
    ) {
        return new PreparationViewModel(appPreferences, yandexDiskCloudAdapter, cloudItemRepository);
    }

}
