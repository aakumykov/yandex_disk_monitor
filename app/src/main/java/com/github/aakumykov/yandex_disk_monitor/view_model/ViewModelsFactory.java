package com.github.aakumykov.yandex_disk_monitor.view_model;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import java.util.Map;

import javax.inject.Inject;
import javax.inject.Provider;

public class ViewModelsFactory extends ViewModelProvider.NewInstanceFactory {

    private final Map<Class<? extends ViewModel>, Provider<ViewModel>> mViewModelProvidersMap;

    @Inject
    public ViewModelsFactory(Map<Class<? extends ViewModel>, Provider<ViewModel>> viewModelProvidersMap) {
        mViewModelProvidersMap = viewModelProvidersMap;
    }

    @NonNull @Override
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (mViewModelProvidersMap.containsKey(modelClass))
            return (T) mViewModelProvidersMap.get(modelClass);
        else
            throw new IllegalArgumentException("Неизвестный класс ViewModel: "+modelClass);
    }
}
