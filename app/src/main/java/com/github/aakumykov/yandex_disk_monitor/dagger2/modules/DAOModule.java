package com.github.aakumykov.yandex_disk_monitor.dagger2.modules;

import com.github.aakumykov.yandex_disk_monitor.dagger2.annotations.AppScope;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.SoundFileStateDAO;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.SoundStateChanger;
import com.github.aakumykov.yandex_disk_monitor.repository.room.AllItemsDAO;
import com.github.aakumykov.yandex_disk_monitor.repository.room.AppDatabase;
import com.github.aakumykov.yandex_disk_monitor.repository.room.CloudItemRecorderDAO;

import dagger.Module;
import dagger.Provides;

@Module
public class DAOModule {

    @AppScope
    @Provides
    AllItemsDAO provideAllItemsDAO(AppDatabase appDatabase) {
        return appDatabase.getAllItemsDAO();
    }


    @AppScope
    @Provides
    CloudItemRecorderDAO provideCloudItemRecorderDAO(AppDatabase appDatabase) {
        return appDatabase.getCloutItemRecorderDAO();
    }

    @AppScope
    @Provides
    SoundFileStateDAO provideSoundFileStateDAO(AppDatabase appDatabase) {
        return appDatabase.getSoundFileStateDAO();
    }

    @Provides
    SoundStateChanger provideSoundStateChanger(SoundFileStateDAO soundFileStateDAO) {
        return new SoundStateChanger(soundFileStateDAO);
    }
}
