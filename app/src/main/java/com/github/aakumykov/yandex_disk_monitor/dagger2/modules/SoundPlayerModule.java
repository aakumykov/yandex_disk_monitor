package com.github.aakumykov.yandex_disk_monitor.dagger2.modules;

import android.content.Context;

import com.github.aakumykov.custom_exo_player.CustomExoPlayer;

import dagger.Module;
import dagger.Provides;

@Module
public class SoundPlayerModule {

    @Provides
    SoundPlayer provideSoundPlayer(Context context) {
        return new CustomExoPlayer(context);
    }
}
