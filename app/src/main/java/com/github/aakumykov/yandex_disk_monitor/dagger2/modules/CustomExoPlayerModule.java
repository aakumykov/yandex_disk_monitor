package com.github.aakumykov.yandex_disk_monitor.dagger2.modules;

import android.content.Context;

import com.github.aakumykov.custom_exo_player.CustomExoPlayer;
import com.github.aakumykov.sound_player_api.SoundPlayer;

import dagger.Module;
import dagger.Provides;

@Module
public class CustomExoPlayerModule {

    @Provides
    SoundPlayer provideSoundPlayer(Context context) {
        return new CustomExoPlayer(context);
    }

    @Provides
    CustomExoPlayer provideCustomExoPlayer(Context context) {
        return new CustomExoPlayer(context);
    }
}
