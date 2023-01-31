package com.github.aakumykov.yandex_disk_monitor.dagger2.mo;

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
    File provideSoundDir(Context context) {
        return new File(context.getCacheDir(), DirsConfig.SOUND_DIR_NAME);
    }
}
