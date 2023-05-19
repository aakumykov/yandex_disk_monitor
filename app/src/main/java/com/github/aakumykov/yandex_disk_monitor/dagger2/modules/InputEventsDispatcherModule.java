package com.github.aakumykov.yandex_disk_monitor.dagger2.modules;

import com.github.aakumykov.yandex_disk_monitor.app_preferences.AppPreferences;
import com.github.aakumykov.yandex_disk_monitor.events.ItemEventsDispatcher;

import org.greenrobot.eventbus.EventBus;

import dagger.Module;
import dagger.Provides;

@Module
public class InputEventsDispatcherModule {

    @Provides
    ItemEventsDispatcher provideInputEventManager(AppPreferences appPreferences, EventBus eventBus) {
        return new ItemEventsDispatcher(appPreferences, eventBus);
    }
}
