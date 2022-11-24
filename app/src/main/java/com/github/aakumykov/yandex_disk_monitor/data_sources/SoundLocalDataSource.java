package com.github.aakumykov.yandex_disk_monitor.data_sources;

import android.content.Context;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.config.DirsConfig;
import com.github.aakumykov.yandex_disk_monitor.config.FilesystemConfig;
import com.github.aakumykov.yandex_disk_monitor.config.RecorderConfig;

import java.io.File;

public class SoundLocalDataSource {

    private final File mSoundDirectory;

    public SoundLocalDataSource(@NonNull Context appContext) {
        mSoundDirectory = new File(appContext.getCacheDir(), DirsConfig.SOUND_DIR_NAME);
    }

    public File fileFor(String cloudItemId) {
        return new File(
                mSoundDirectory,
                cloudItemId + FilesystemConfig.EXTENSION_SEPERATOR + RecorderConfig.FILE_EXTENSION
        );
    }
}
