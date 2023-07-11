package com.github.aakumykov.yandex_disk_monitor.dagger2.modules;

import android.content.Context;

import com.github.aakumykov.yandex_disk_monitor.dagger2.annotations.AppScope;
import com.github.aakumykov.yandex_disk_monitor.dual_page_exo_player.DualPageExoPlayer;
import com.google.android.exoplayer2.ExoPlayer;

import dagger.Module;
import dagger.Provides;

@Module
public class ExoPlayerModule {

    @AppScope
    @Provides
    ExoPlayer provideExoPlayer(Context context) {
        return new ExoPlayer.Builder(context).build();
    }

    @AppScope
    @Provides
    DualPageExoPlayer provideDualPageExoPlayer(ExoPlayer exoPlayer) {
        return new DualPageExoPlayer(exoPlayer);
    }
}
