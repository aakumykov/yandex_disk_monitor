package com.github.aakumykov.yandex_disk_monitor.dagger2.modules;

import com.github.aakumykov.yandex_disk_monitor.comment_player_new.sound_state.RAMSoundStateManager;
import com.github.aakumykov.yandex_disk_monitor.dagger2.annotations.AppScope;

import dagger.Module;
import dagger.Provides;

@Module
public class SoundStateModule {

    @AppScope
    @Provides
    RAMSoundStateManager provideRAMSoundStateManager() {
        return new RAMSoundStateManager();
    }
}
