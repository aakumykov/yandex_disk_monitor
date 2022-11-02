package com.github.aakumykov.yandex_disk_monitor.dagger2.modules;

import android.content.Context;

import androidx.work.WorkManager;

import com.github.aakumykov.yandex_disk_monitor.dagger2.annotations.AppScope;

import dagger.Module;
import dagger.Provides;

@Module
public class WorkManagerModule {

    @AppScope
    @Provides
    WorkManager provideWorkManager(Context appContext) {
        return WorkManager.getInstance(appContext);
    }
}
