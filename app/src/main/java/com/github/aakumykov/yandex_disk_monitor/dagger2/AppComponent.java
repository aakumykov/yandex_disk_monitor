package com.github.aakumykov.yandex_disk_monitor.dagger2;

import com.github.aakumykov.yandex_disk_monitor.app_preferences.AppPreferences;
import com.github.aakumykov.yandex_disk_monitor.dagger2.annotations.AppScope;
import com.github.aakumykov.yandex_disk_monitor.dagger2.modules.AppModule;

import dagger.Component;

@AppScope
@Component(modules = {
        AppModule.class
})
public abstract class AppComponent {

    public abstract AppPreferences getAppPreferences();
}
