package com.github.aakumykov.yandex_disk_monitor.dagger2.modules;

import com.github.aakumykov.yandex_disk_monitor.config.RecorderConfig;
import com.github.aakumykov.yandex_disk_monitor.dagger2.annotations.AppScope;
import com.github.aakumykov.yandex_disk_monitor.file_data_source.file_name_generator.FileNameGenerator;
import com.github.aakumykov.yandex_disk_monitor.file_data_source.file_name_generator.SoundLocalFileNameGenerator;
import com.github.aakumykov.yandex_disk_monitor.file_data_source.file_name_generator.VideoLocalFileNameGenerator;

import javax.inject.Named;

import dagger.Module;
import dagger.Provides;

@Module
public class FileNameGeneratorsModule {

    @AppScope
    @Provides
    @Named("sound_local")
    FileNameGenerator provideSoundLocalFileNameGenerator() {
        return new SoundLocalFileNameGenerator(RecorderConfig.FILE_EXTENSION);
    }

    @AppScope
    @Provides
    @Named("video_local")
    FileNameGenerator videoFileNameGenerator() {
        return new VideoLocalFileNameGenerator();
    }

    // TODO: убрать
    @AppScope
    @Provides
    SoundLocalFileNameGenerator provideSoundLocalFileNameGeneratorDirectly() {
        return new SoundLocalFileNameGenerator(RecorderConfig.FILE_EXTENSION);
    }
}
