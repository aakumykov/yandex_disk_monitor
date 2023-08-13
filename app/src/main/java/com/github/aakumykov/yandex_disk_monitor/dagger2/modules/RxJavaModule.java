package com.github.aakumykov.yandex_disk_monitor.dagger2.modules;

import com.github.aakumykov.yandex_disk_monitor.dagger2.annotations.AppScope;

import dagger.Module;
import dagger.Provides;
import io.reactivex.disposables.CompositeDisposable;

@Module
public class RxJavaModule {

    @Provides
    @AppScope
    CompositeDisposable provideCompositeDisposable() {
        return new CompositeDisposable();
    }
}
