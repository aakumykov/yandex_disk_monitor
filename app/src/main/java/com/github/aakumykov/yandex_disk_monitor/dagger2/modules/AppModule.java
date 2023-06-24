package com.github.aakumykov.yandex_disk_monitor.dagger2.modules;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;
import androidx.preference.PreferenceManager;

import com.github.aakumykov.yandex_disk_monitor.App;
import com.github.aakumykov.yandex_disk_monitor.app_preferences.AppPreferences;
import com.github.aakumykov.yandex_disk_monitor.app_preferences.NewAppPreferences;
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

    @AppScope
    @Provides
    SharedPreferences provideDefaultSharedPreferences(Context context) {
        return PreferenceManager.getDefaultSharedPreferences(context);
    }

    // TODO: переименовать, чтобы отличать
    // SharedAppPReferences (это не то же самое, что системные SharedPreferences! Это собственный класс.
    @AppScope
    @Provides
    AppPreferences provideAppPreferences(Context context, SharedPreferences sharedPreferences) {
        return new SharedAppPreferences(context, sharedPreferences);
    }

    @AppScope
    @Provides
    NewAppPreferences provideNewAppPreferences(Context context, SharedPreferences sharedPreferences) {
        return new NewAppPreferences(context, sharedPreferences);
    }

    // AppDatabase (Room)
    @AppScope
    @Provides
    AppDatabase provideAppComponent(App app) {
        return app.getAppDatabaseNotStatically();
    }
}
