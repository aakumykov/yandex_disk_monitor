package com.github.aakumykov.yandex_disk_monitor.dagger2.modules;

import android.content.Context;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.app_preferences.AppPreferences;
import com.github.aakumykov.yandex_disk_monitor.app_preferences.SharedAppPreferences;
import com.github.aakumykov.yandex_disk_monitor.dagger2.annotations.AppScope;

import dagger.Module;
import dagger.Provides;

@Module
public class AppModule {

    private final Context mAppContext;

    public AppModule(@NonNull Context appContext) {
        mAppContext = appContext;
    }

    @AppScope
    @Provides
    Context provideAppContext() {
        return mAppContext;
    }

    @AppScope
    @Provides
    AppPreferences provideAppPreferences(Context context) {
        return new SharedAppPreferences(context);
    }
}
