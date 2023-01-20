package com.github.aakumykov.yandex_disk_monitor.dagger2.modules;

import com.github.aakumykov.yandex_disk_monitor.dagger2.annotations.AppScope;

import org.greenrobot.eventbus.EventBus;

import dagger.Module;
import dagger.Provides;

@Module
public class EventBusModule {

    /* Scope-аннотация не очень-то нужна, так как EventBus сама по себе
    * существует в виде синглтона. Но пусть будет как обозначение области видимости. */
    @AppScope
    @Provides
    EventBus provideEventBus() {
        return EventBus.getDefault();
    }
}
