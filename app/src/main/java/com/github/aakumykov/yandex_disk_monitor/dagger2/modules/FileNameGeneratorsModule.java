package com.github.aakumykov.yandex_disk_monitor.dagger2.modules;

import com.github.aakumykov.yandex_disk_monitor.config.RecorderConfig;
import com.github.aakumykov.yandex_disk_monitor.dagger2.annotations.AppScope;
import com.github.aakumykov.yandex_disk_monitor.file_data_source.file_name_generator.SoundLocalFileNameGenerator;
import com.github.aakumykov.yandex_disk_monitor.file_data_source.file_name_generator.VideoLocalFileNameGenerator;

import dagger.Module;
import dagger.Provides;

@Module
public class FileNameGeneratorsModule {

    @AppScope
    @Provides
    SoundLocalFileNameGenerator provideSoundLocalFileNameGenerator() {
        return new SoundLocalFileNameGenerator(RecorderConfig.FILE_EXTENSION);
    }

    @AppScope
    @Provides
    VideoLocalFileNameGenerator videoFileNameGenerator() {
        return new VideoLocalFileNameGenerator();
    }
}
