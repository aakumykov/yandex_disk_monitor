package com.github.aakumykov.yandex_disk_monitor.data_sources;

import com.github.aakumykov.yandex_disk_monitor.app_preferences.AppPreferences;
import com.github.aakumykov.yandex_disk_monitor.config.DirsConfig;
import com.github.aakumykov.yandex_disk_monitor.config.FilesystemConfig;
import com.github.aakumykov.yandex_disk_monitor.config.RecorderConfig;

public class SoundRemoteDataSource {

    // TODO: заменить на какой-нибудь ShareNameProvider
    private final AppPreferences mAppPreferences;

    public SoundRemoteDataSource(AppPreferences appPreferences) {
        mAppPreferences = appPreferences;
    }

    public String getFileNameFor(String cloudItemId) {
        return mAppPreferences.getShareName() + FilesystemConfig.DIRECTORY_SEPARATOR +
                DirsConfig.SOUND_DIR_NAME + FilesystemConfig.DIRECTORY_SEPARATOR +
                cloudItemId + FilesystemConfig.EXTENSION_SEPERATOR +
                RecorderConfig.FILE_EXTENSION;
    }
}
