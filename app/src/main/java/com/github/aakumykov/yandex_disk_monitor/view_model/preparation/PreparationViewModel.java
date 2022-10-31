package com.github.aakumykov.yandex_disk_monitor.view_model.preparation;

import androidx.lifecycle.ViewModel;

import com.github.aakumykov.yandex_disk_monitor.app_preferences.AppPreferences;
import com.github.aakumykov.yandex_disk_monitor.cloud_adapters.yandex_disk.YandexDiskCloudAdapter;

public class PreparationViewModel extends ViewModel {

    private final AppPreferences mAppPreferences;
    private final YandexDiskCloudAdapter mYandexDiskCloudAdapter;

    public PreparationViewModel(AppPreferences appPreferences,
                                YandexDiskCloudAdapter yandexDiskCloudAdapter
    ) {
        mAppPreferences = appPreferences;
        mYandexDiskCloudAdapter = yandexDiskCloudAdapter;
    }
}
