package com.github.aakumykov.yandex_disk_monitor.dagger2.modules;

import com.github.aakumykov.yandex_disk_monitor.dagger2.annotations.AppScope;

import javax.inject.Provider;

import dagger.Module;
import dagger.Provides;
import io.reactivex.disposables.CompositeDisposable;

@Module
public class RxJavaModule {

    @Provides
    @AppScope
    Provider<CompositeDisposable> provideCompositeDisposableProvider() {
        return new Provider<CompositeDisposable>() {
            @Override
            public CompositeDisposable get() {
                return new CompositeDisposable();
            }
        };
    }
}
