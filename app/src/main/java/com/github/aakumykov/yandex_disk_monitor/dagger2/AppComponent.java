package com.github.aakumykov.yandex_disk_monitor.dagger2;

import com.github.aakumykov.yandex_disk_monitor.app_preferences.AppPreferences;
import com.github.aakumykov.yandex_disk_monitor.dagger2.annotations.AppScope;
import com.github.aakumykov.yandex_disk_monitor.dagger2.modules.AppModule;
import com.github.aakumykov.yandex_disk_monitor.dagger2.modules.CloudAdaptersModule;
import com.github.aakumykov.yandex_disk_monitor.dagger2.modules.RepositoryModule;
import com.github.aakumykov.yandex_disk_monitor.dagger2.modules.ViewModelsModule;
import com.github.aakumykov.yandex_disk_monitor.view_model.ViewModelsFactory;

import dagger.Component;

@AppScope
@Component(modules = {
        AppModule.class,
        ViewModelsModule.class,
        CloudAdaptersModule.class,
        RepositoryModule.class
})
public interface AppComponent {

    ViewModelsFactory getViewModelsFactory();
    AppPreferences getAppPreferences();
}
