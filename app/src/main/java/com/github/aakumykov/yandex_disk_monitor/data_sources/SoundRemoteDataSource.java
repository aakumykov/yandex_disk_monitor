package com.github.aakumykov.yandex_disk_monitor.data_sources;

import static com.github.aakumykov.argument_utils.ArgumentUtils.checkNotNull;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.app_preferences.AppPreferences;
import com.github.aakumykov.yandex_disk_monitor.config.DirsConfig;
import com.github.aakumykov.yandex_disk_monitor.config.FilesystemConfig;
import com.github.aakumykov.yandex_disk_monitor.config.RecorderConfig;
import com.gitlab.aakumykov.yandex_disk_utils.exceptions.BadResponseException;
import com.gitlab.aakumykov.yandex_disk_utils.file_checker.YandexDiskFileChecker;
import com.gitlab.aakumykov.yandex_disk_utils.file_downloader.YandexDiskFileDownloader;
import com.gitlab.aakumykov.yandex_disk_utils.file_uploader.YandexDiskFileUploader;

import java.io.File;
import java.io.IOException;

public class SoundRemoteDataSource {

    private final String mResourceKey;
    private final String mShareName;
    private final YandexDiskFileChecker mYandexDiskFileChecker;
    private final YandexDiskFileDownloader mYandexDiskFileDownloader;
    private final YandexDiskFileUploader mYandexDiskFileUploader;


    public SoundRemoteDataSource(AppPreferences appPreferences,
                                 YandexDiskFileChecker yandexDiskFileChecker,
                                 YandexDiskFileDownloader yandexDiskFileDownloader,
                                 YandexDiskFileUploader yandexDiskFileUploader) {
        mYandexDiskFileUploader = yandexDiskFileUploader;
        mYandexDiskFileDownloader = yandexDiskFileDownloader;
        mYandexDiskFileChecker = yandexDiskFileChecker;

        mResourceKey = appPreferences.getResourceKey();
        checkNotNull(mResourceKey);

        mShareName = appPreferences.getShareName();
        checkNotNull(mShareName);
    }


    // Временный метод
    public String remoteDirName() {
        return mShareName + FilesystemConfig.DIRECTORY_SEPARATOR + DirsConfig.SOUND_DIR_NAME;
    }

    // Временный метод
    public String remoteFileName(String itemId) {
        return itemId + FilesystemConfig.EXTENSION_SEPERATOR + RecorderConfig.FILE_EXTENSION;
    }


    public boolean fileExists(String itemId) throws BadResponseException, IOException {
        return fileExists(mResourceKey, getFilePathFor(itemId));
    }

    public File getSoundFile(@NonNull String cloudItemId, @NonNull File targetFile) throws BadResponseException, IOException {

        final String filePath = getFilePathFor(cloudItemId);

        checkNotNull(targetFile);
        checkNotNull(filePath);

        mYandexDiskFileDownloader.downloadFile(
                    mResourceKey,
                    filePath,
                    targetFile);

        return targetFile;
    }

    public void putSoundFile(@NonNull File sourceFile, @NonNull String cloidItemId) {

    }


    String getFilePathFor(String cloudItemId) {
        return mShareName + FilesystemConfig.DIRECTORY_SEPARATOR +
                DirsConfig.SOUND_DIR_NAME + FilesystemConfig.DIRECTORY_SEPARATOR +
                cloudItemId + FilesystemConfig.EXTENSION_SEPERATOR +
                RecorderConfig.FILE_EXTENSION;
    }

    private boolean fileExists(String resourceKey, String remoteSoundFilePath) throws IOException, BadResponseException {
        return mYandexDiskFileChecker.fileExists(resourceKey, remoteSoundFilePath);
    }

}
