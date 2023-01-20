package com.github.aakumykov.yandex_disk_monitor.dagger2.modules;

import com.github.aakumykov.yandex_disk_monitor.ItemEventsDispatcher;

import org.greenrobot.eventbus.EventBus;

import dagger.Module;
import dagger.Provides;

@Module
public class InputEventsDispatcherModule {

    @Provides
    ItemEventsDispatcher provideInputEventManager(EventBus eventBus) {
        return new ItemEventsDispatcher(eventBus);
    }
}
