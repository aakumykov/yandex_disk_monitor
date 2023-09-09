package com.github.aakumykov.yandex_disk_monitor.dagger2.modules;

import android.content.Context;

import com.github.aakumykov.yandex_disk_monitor.dagger2.annotations.AppScope;

import java.io.File;

import dagger.Module;
import dagger.Provides;

@Module
public class FileSystemModule {

    @AppScope
    @Provides
    File provideCacheDir(Context context) {
        return context.getCacheDir();
    }
}
