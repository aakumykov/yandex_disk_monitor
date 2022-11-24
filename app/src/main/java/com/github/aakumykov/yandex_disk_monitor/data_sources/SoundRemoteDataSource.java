package com.github.aakumykov.yandex_disk_monitor.data_sources;

import static com.github.aakumykov.argument_utils.ArgumentUtils.checkNotNull;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.github.aakumykov.yandex_disk_monitor.app_preferences.AppPreferences;
import com.github.aakumykov.yandex_disk_monitor.config.DirsConfig;
import com.github.aakumykov.yandex_disk_monitor.config.FilesystemConfig;
import com.github.aakumykov.yandex_disk_monitor.config.RecorderConfig;
import com.gitlab.aakumykov.yandex_disk_file_uploader.YandexDiskFileUploader;
import com.gitlab.aakumykov.yandex_disk_utils.exceptions.BadResponseException;
import com.gitlab.aakumykov.yandex_disk_utils.file_downloader.YandexDiskFileDownloader;

import java.io.File;
import java.io.IOException;

public class SoundRemoteDataSource {

    // TODO: заменить на какой-нибудь ShareNameProvider
    private final AppPreferences mAppPreferences;
    private final YandexDiskFileUploader mYandexDiskFileUploader;
    private final YandexDiskFileDownloader mYandexDiskFileDownloader;

    public SoundRemoteDataSource(AppPreferences appPreferences,
                                 YandexDiskFileUploader yandexDiskFileUploader,
                                 YandexDiskFileDownloader yandexDiskFileDownloader) {
        mAppPreferences = appPreferences;
        mYandexDiskFileUploader = yandexDiskFileUploader;
        mYandexDiskFileDownloader = yandexDiskFileDownloader;
    }

    public String getFilePathFor(String cloudItemId) {
        return mAppPreferences.getShareName() + FilesystemConfig.DIRECTORY_SEPARATOR +
                DirsConfig.SOUND_DIR_NAME + FilesystemConfig.DIRECTORY_SEPARATOR +
                cloudItemId + FilesystemConfig.EXTENSION_SEPERATOR +
                RecorderConfig.FILE_EXTENSION;
    }

    @Nullable
    public File getSoundFile(@NonNull String cloudItemId, @NonNull File targetFile) {

        final String resourceKey = mAppPreferences.getResourceKey();
        final String filePath = getFilePathFor(cloudItemId);

        checkNotNull(resourceKey);
        checkNotNull(targetFile);
        checkNotNull(filePath);

        try {
            mYandexDiskFileDownloader.downloadFile(
                    resourceKey,
                    filePath,
                    targetFile);

            return targetFile;

        } catch (IOException | BadResponseException e) {
            e.printStackTrace();
            return null;
        }
    }

    public void putSoundFile(@NonNull File sourceFile, @NonNull String cloidItemId) {

    }
}
