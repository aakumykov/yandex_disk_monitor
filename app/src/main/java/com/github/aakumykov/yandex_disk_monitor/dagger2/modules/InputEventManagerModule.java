package com.github.aakumykov.yandex_disk_monitor.dagger2.modules;

import com.github.aakumykov.yandex_disk_monitor.InputEventManager;

import org.greenrobot.eventbus.EventBus;

import dagger.Module;
import dagger.Provides;

@Module
public class InputEventManagerModule {

    @Provides
    InputEventManager provideInputEventManager(EventBus eventBus) {
        return new InputEventManager(eventBus);
    }
}
