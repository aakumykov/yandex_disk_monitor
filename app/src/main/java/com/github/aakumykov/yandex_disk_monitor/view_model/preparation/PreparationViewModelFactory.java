package com.github.aakumykov.yandex_disk_monitor.view_model.preparation;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.github.aakumykov.yandex_disk_monitor.app_preferences.AppPreferences;
import com.github.aakumykov.yandex_disk_monitor.cloud_adapters.yandex_disk.YandexDiskCloudAdapter;

public class PreparationViewModelFactory extends ViewModelProvider.NewInstanceFactory {

    private final AppPreferences mAppPreferences;
    private final YandexDiskCloudAdapter mYandexDiskCloudAdapter;

    public PreparationViewModelFactory(AppPreferences appPreferences,
                                       YandexDiskCloudAdapter yandexDiskCloudAdapter) {
        mAppPreferences = appPreferences;
        mYandexDiskCloudAdapter = yandexDiskCloudAdapter;
    }

    @NonNull @Override
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        return (T) new PreparationViewModel(mAppPreferences, mYandexDiskCloudAdapter);
    }
}
