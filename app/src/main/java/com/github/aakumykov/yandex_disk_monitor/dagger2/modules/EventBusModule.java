package com.github.aakumykov.yandex_disk_monitor.dagger2.modules;

import org.greenrobot.eventbus.EventBus;

import dagger.Module;
import dagger.Provides;

@Module
public class EventBusModule {

    @Provides
    EventBus provideEventBus() {
        return EventBus.getDefault();
    }
}
