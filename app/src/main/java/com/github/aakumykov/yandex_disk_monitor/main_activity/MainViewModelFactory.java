package com.github.aakumykov.yandex_disk_monitor.main_activity;

import androidx.annotation.NonNull;
import androidx.lifecycle.AbstractSavedStateViewModelFactory;
import androidx.lifecycle.SavedStateHandle;
import androidx.lifecycle.ViewModel;

import com.github.aakumykov.yandex_disk_monitor.cloud_adapter.yandex_disk.YandexDiskAdapter;

public class MainViewModelFactory extends AbstractSavedStateViewModelFactory {

    private final YandexDiskAdapter mYandexDiskAdapter;

    public MainViewModelFactory(YandexDiskAdapter yandexDiskAdapter) {
        mYandexDiskAdapter = yandexDiskAdapter;
    }

    @NonNull @Override
    protected <T extends ViewModel> T create(@NonNull String key,
                                             @NonNull Class<T> modelClass,
                                             @NonNull SavedStateHandle savedStateHandle) {
        return (T) new MainViewModel(mYandexDiskAdapter, savedStateHandle);
    }
}
