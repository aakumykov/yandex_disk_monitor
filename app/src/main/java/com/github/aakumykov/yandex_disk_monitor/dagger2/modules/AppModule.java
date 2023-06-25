package com.github.aakumykov.yandex_disk_monitor.dagger2.modules;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Resources;

import androidx.annotation.NonNull;
import androidx.preference.PreferenceManager;

import com.github.aakumykov.yandex_disk_monitor.App;
import com.github.aakumykov.yandex_disk_monitor.app_preferences.AppPreferences;
import com.github.aakumykov.yandex_disk_monitor.app_preferences.SharedAppPreferences;
import com.github.aakumykov.yandex_disk_monitor.dagger2.annotations.AppScope;
import com.github.aakumykov.yandex_disk_monitor.repository.room.AppDatabase;

import dagger.Module;
import dagger.Provides;

@Module
public class AppModule {

    private final App mApp;

    public AppModule(@NonNull App app) {
        mApp = app;
    }

    // Класс App.
    @AppScope
    @Provides
    App provideApp() {
        return mApp;
    }

    // Application context
    @AppScope
    @Provides
    Context provideAppContext(App app) {
        return app.getApplicationContext();
    }

    // TODO: переименовать, чтобы отличать
    // SharedAppPReferences (это не то же самое, что системные SharedPreferences! Это собственный класс.
    @AppScope
    @Provides
    AppPreferences provideAppPreferences(Context context) {
        return new SharedAppPreferences(context);
    }

    @AppScope
    @Provides
    SharedPreferences provideDefaultSharedPreferences(Context context) {
        return PreferenceManager.getDefaultSharedPreferences(context);
    }

    @AppScope
    @Provides
    Resources provideResources(Context context) {
        return context.getResources();
    }

    // AppDatabase (Room)
    @AppScope
    @Provides
    AppDatabase provideAppComponent(App app) {
        return app.getAppDatabaseNotStatically();
    }
}
