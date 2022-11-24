package com.github.aakumykov.yandex_disk_monitor.dagger2.modules;

import com.github.aakumykov.yandex_disk_monitor.app_preferences.AppPreferences;
import com.github.aakumykov.yandex_disk_monitor.dagger2.annotations.AppScope;
import com.github.aakumykov.yandex_disk_monitor.data_sources.RemoteSoundDataSource;

import dagger.Module;
import dagger.Provides;

@Module
public class DataSourcesModule {

    @AppScope
    @Provides
    RemoteSoundDataSource provideRemoteSoundDataSource(AppPreferences appPreferences) {
        return new RemoteSoundDataSource(appPreferences);
    }
}
