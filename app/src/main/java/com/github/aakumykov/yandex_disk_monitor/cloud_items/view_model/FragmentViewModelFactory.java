package com.github.aakumykov.yandex_disk_monitor.cloud_items.view_model;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.github.aakumykov.yandex_disk_monitor.cloud_adapter.yandex_disk.YandexDiskAdapter;

public class FragmentViewModelFactory implements ViewModelProvider.Factory {

    private final YandexDiskAdapter mYandexDiskAdapter;

    public FragmentViewModelFactory(YandexDiskAdapter yandexDiskAdapter) {
        mYandexDiskAdapter = yandexDiskAdapter;
    }

    @NonNull @Override
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        return (T) new FragmentViewModel(mYandexDiskAdapter);
    }
}
