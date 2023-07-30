package com.github.aakumykov.yandex_disk_monitor.dagger2.modules;

import com.github.aakumykov.yandex_disk_monitor.App;
import com.github.aakumykov.yandex_disk_monitor.dagger2.annotations.AppScope;
import com.github.aakumykov.yandex_disk_monitor.repository.room.AppDatabase;
import com.github.aakumykov.yandex_disk_monitor.repository.room.CloudItemErrorSettingDAO;

import dagger.Module;
import dagger.Provides;

/**
 * Предоставляет AppDatabase и DAO-объекты.
 */
@Module
public class RoomModule {

    @AppScope
    @Provides
    AppDatabase provideAppDatabase(App app) {
        return app.getAppDatabaseNotStatically();
    }

    @AppScope
    @Provides
    CloudItemErrorSettingDAO provideCloudItemErrorSettingDAO(AppDatabase appDatabase) {
        return appDatabase.getCloudItemErrorWritingDAO();
    }
}
