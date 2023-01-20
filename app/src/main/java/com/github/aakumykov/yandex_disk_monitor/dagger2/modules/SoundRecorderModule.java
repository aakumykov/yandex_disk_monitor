package com.github.aakumykov.yandex_disk_monitor.dagger2.modules;

import com.github.aakumykov.simple_audio_recorder.AudioRecorder;
import com.github.aakumykov.simple_audio_recorder.SimpleAudioRecorder;

import dagger.Module;
import dagger.Provides;

@Module
public class SoundRecorderModule {

    @Provides
    AudioRecorder provideAudioRecorder() {
        return new SimpleAudioRecorder();
    }


}
