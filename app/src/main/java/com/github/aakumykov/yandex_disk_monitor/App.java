package com.github.aakumykov.yandex_disk_monitor;

import android.app.Application;
import android.content.Context;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.room.Room;

import com.github.aakumykov.yandex_disk_monitor.app_preferences.AppPreferences;
import com.github.aakumykov.yandex_disk_monitor.config.DbConfig;
import com.github.aakumykov.yandex_disk_monitor.config.DirsConfig;
import com.github.aakumykov.yandex_disk_monitor.dagger2.AppComponent;
import com.github.aakumykov.yandex_disk_monitor.dagger2.DaggerAppComponent;
import com.github.aakumykov.yandex_disk_monitor.dagger2.DaggerItemViewComponent;
import com.github.aakumykov.yandex_disk_monitor.dagger2.ItemViewComponent;
import com.github.aakumykov.yandex_disk_monitor.dagger2.modules.AppModule;
import com.github.aakumykov.yandex_disk_monitor.interfaces.TimeRepository;
import com.github.aakumykov.yandex_disk_monitor.repository.room.AppDatabase;
import com.github.aakumykov.yandex_disk_monitor.repository.time.SharedPrefsTimeRepository;

import org.greenrobot.eventbus.EventBus;

import java.io.File;

import cat.ereza.customactivityoncrash.config.CaocConfig;

public class App extends Application {

    private static final String SHARED_PREFS_NAME = "app_preferences";
    private static final String KEY_OLD_LAUNCH_TIME = "OLD_LAUNCH_TIME";
    private static final String KEY_CURRENT_LAUNCH_TIME = "NEW_LAUNCH_TIME";
    private static AppDatabase sAppDatabase;
    private static AppComponent sAppComponent;
    private static ItemViewComponent sItemViewComponent;

    public static AppPreferences preferences() {
        return getAppComponentStatic().getAppPreferences();
    }

    @Override
    public void onCreate() {
        super.onCreate();
        prepareEventBus();
        prepareDagger();
        prepareRoom(this);
        prepareCacheDirs();
        prepareCustomCrashActivity();
        saveLaunchTime();
    }

    public AppComponent getAppComponent() {
        return sAppComponent;
    }

    /**
     * Возвращает статическое поле класса App, которое инициализируется динамически (!)
     * В предположении, что компонент Dagger2 не будет запрошен раньше, чем отработает
     * метод App.onCreate()
     * @return Dagger2-компонент AppComponent.
     */
    public static AppComponent getAppComponentStatic() {
        return sAppComponent;
    }

    public static ItemViewComponent getItemViewComponentStatic() {
        return sItemViewComponent;
    }


    private void prepareEventBus() {
        EventBus.builder().throwSubscriberException(true).installDefaultEventBus();
    }

    private void prepareDagger() {
        sAppComponent = DaggerAppComponent.builder()
                .appModule(new AppModule(this))
                .build();

        sItemViewComponent = DaggerItemViewComponent.create();
    }

    private static void prepareRoom(@NonNull Context applicationContext) {
        sAppDatabase = Room
                .databaseBuilder(applicationContext, AppDatabase.class, DbConfig.DB_NAME)
                .fallbackToDestructiveMigration()
                .allowMainThreadQueries() // FIXME: убрать
                .build();
    }

    private void prepareCacheDirs() {
        createCacheDirIfNotExists(DirsConfig.PREVIEW_DIR_NAME);
        createCacheDirIfNotExists(DirsConfig.IMAGES_DIR_NAME);
    }

    private void prepareCustomCrashActivity() {
        CaocConfig.Builder.create()
                .enabled(true)
                .backgroundMode(CaocConfig.BACKGROUND_MODE_SHOW_CUSTOM)
                .logErrorOnRestart(true)
                .trackActivities(true)
                .minTimeBetweenCrashesMs(2000)
                .apply();
    }

    private void saveLaunchTime() {

        final TimeRepository timeRepository = SharedPrefsTimeRepository.getInstance(this);
        timeRepository.saveAppLaunchTime();

        /*final SharedPreferences sp = getSharedPreferences(SHARED_PREFS_NAME, MODE_PRIVATE);

        final long previousLaunchTime = sp.getLong(KEY_CURRENT_LAUNCH_TIME, 0L);
        final long currentTime = new Date().getTime();

        sp.edit().putLong(KEY_OLD_LAUNCH_TIME, previousLaunchTime).apply();
        sp.edit().putLong(KEY_CURRENT_LAUNCH_TIME, currentTime).apply();*/
    }

    private void createCacheDirIfNotExists(String dirName) {
        File dir = new File(getCacheDir(), dirName);
        if (!dir.exists())
            if (!dir.mkdir())
                Toast.makeText(this,
                        getString(R.string.APP_cannot_create_cache_dir, dirName),
                        Toast.LENGTH_SHORT).show();
    }

    public static synchronized AppDatabase getAppDatabase(@NonNull Context context) {
        if (null == sAppDatabase)
            prepareRoom(context);
        return sAppDatabase;
    }

    public AppDatabase getAppDatabaseNotStatically() {
        if (null == sAppDatabase)
            throw new IllegalStateException("AppDatabase is null");
        return sAppDatabase;
    }


    public static long getLastLaunchTime(@NonNull Context context) {
        return context.getSharedPreferences(SHARED_PREFS_NAME, Context.MODE_PRIVATE)
                .getLong(KEY_OLD_LAUNCH_TIME, 0L);
    }
}
