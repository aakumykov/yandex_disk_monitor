package com.github.aakumykov.yandex_disk_monitor.dagger2.modules;

import java.io.File;

import javax.inject.Named;

import dagger.Module;
import dagger.Provides;

@Module
public class DirectoriesModule {

    @Named("sound")
    @Provides
    File provideSoundDir() {

    }
}
