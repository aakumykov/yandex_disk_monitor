package com.github.aakumykov.yandex_disk_monitor.dagger2.modules;

import com.github.aakumykov.yandex_disk_monitor.dagger2.annotations.AppScope;
import com.github.aakumykov.yandex_disk_monitor.repository.room.AllItemsDAO;
import com.github.aakumykov.yandex_disk_monitor.repository.room.AppDatabase;

import dagger.Module;
import dagger.Provides;

@Module
public class DAOModule {

    @AppScope
    @Provides
    AllItemsDAO provideAllItemsDAO(AppDatabase appDatabase) {
        return appDatabase.getAllItemsDAO();
    }
}
