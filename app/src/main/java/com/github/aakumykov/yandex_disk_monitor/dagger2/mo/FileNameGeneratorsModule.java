package com.github.aakumykov.yandex_disk_monitor.dagger2.mo;

import com.github.aakumykov.yandex_disk_monitor.TempFileNameGenerator;
import com.github.aakumykov.yandex_disk_monitor.config.RecorderConfig;
import com.github.aakumykov.yandex_disk_monitor.config.TempFileConfig;
import com.github.aakumykov.yandex_disk_monitor.sound_data_source.file_name_generator.FileNameGenerator;
import com.github.aakumykov.yandex_disk_monitor.sound_data_source.file_name_generator.SoundLocalFileNameGenerator;

import javax.inject.Named;

import dagger.Module;

@Module
public class FileNameGeneratorsModule {

    @Named("temp")
    FileNameGenerator provideTempFileNameGenerator() {
        return new TempFileNameGenerator(TempFileConfig.TEMP_FILE_EXTENSION);
    }

    @Named("sound_local")
    FileNameGenerator provideSoundLocalFileNameGenerator() {
        return new SoundLocalFileNameGenerator(RecorderConfig.FILE_EXTENSION);
    }
}
