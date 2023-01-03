package com.github.aakumykov.yandex_disk_monitor.utils;

import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import androidx.lifecycle.ViewModelStoreOwner;

import com.github.aakumykov.yandex_disk_monitor.App;

public class DaggerViewModelsHelper {

    public static <T extends ViewModel> T get(ViewModelStoreOwner viewModelStoreOwner,
                                              Class<T> viewModelClass) {
        return new ViewModelProvider(viewModelStoreOwner,
                App.getAppComponentStatic().getViewModelsFactory()).get(viewModelClass);
    }
}
