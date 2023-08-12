package com.github.aakumykov.yandex_disk_monitor.dagger2.modules;

import android.content.Context;

import com.github.aakumykov.yandex_disk_monitor.config.DirsConfig;

import java.io.File;

import javax.inject.Named;

import dagger.Module;
import dagger.Provides;

@Module
public class DirsModule {

    @Provides
    @Named("sound_dir")
    File provideSoundDir(Context appContext) {
        return new File(appContext.getCacheDir(), DirsConfig.SOUND_DIR_NAME);
    }

    @Provides
    @Named("video_dir")
    File provideVideoDir(Context appContext) {
        return new File(appContext.getCacheDir(), DirsConfig.VIDEO_DIR_NAME);
    }
}
