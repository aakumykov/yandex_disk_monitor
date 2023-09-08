package com.github.aakumykov.yandex_disk_monitor.data_sources;

import static com.github.aakumykov.argument_utils.ArgumentUtils.checkNotNull;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.app_preferences.AppPreferences;
import com.github.aakumykov.yandex_disk_monitor.comment_player_new.SoundStateManager;
import com.github.aakumykov.yandex_disk_monitor.config.DirsConfig;
import com.github.aakumykov.yandex_disk_monitor.config.FilesystemConfig;
import com.github.aakumykov.yandex_disk_monitor.config.RecorderConfig;
import com.github.aakumykov.yandex_disk_monitor.enums.SoundFileState;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.gitlab.aakumykov.yandex_disk_utils.exceptions.BadResponseException;
import com.gitlab.aakumykov.yandex_disk_utils.file_checker.YandexDiskFileChecker;
import com.gitlab.aakumykov.yandex_disk_utils.file_downloader.YandexDiskFileDownloader;
import com.gitlab.aakumykov.yandex_disk_utils.file_uploader.YandexDiskFileUploader;

import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.io.IOException;

public class SoundRemoteDataSource {

    private final String mResourceKey;
    private final String mShareName;
    private final YandexDiskFileChecker mYandexDiskFileChecker;
    private final YandexDiskFileDownloader mYandexDiskFileDownloader;
    private final YandexDiskFileUploader mYandexDiskFileUploader;
    private final SoundStateManager mSoundStateManager;

    public SoundRemoteDataSource(AppPreferences appPreferences,
                                 YandexDiskFileChecker yandexDiskFileChecker,
                                 YandexDiskFileDownloader yandexDiskFileDownloader,
                                 YandexDiskFileUploader yandexDiskFileUploader,
                                 SoundStateManager soundStateManager
    ) {
        mYandexDiskFileUploader = yandexDiskFileUploader;
        mYandexDiskFileDownloader = yandexDiskFileDownloader;
        mYandexDiskFileChecker = yandexDiskFileChecker;
        mSoundStateManager = soundStateManager;

        mResourceKey = appPreferences.getResourceKey();
        checkNotNull(mResourceKey);

        mShareName = appPreferences.getShareName();
        checkNotNull(mShareName);
    }


    public boolean fileExists(String itemId) throws BadResponseException, IOException {
        final String filePath = filePathForDownloading(itemId);
        return fileExists(mResourceKey, filePath);
    }

    public boolean hasFileFor(@NotNull CloudItem cloudItem) throws BadResponseException, IOException {
        return fileExists(cloudItem.id);
    }

    public File getSoundFile(@NonNull String cloudItemId, @NonNull File targetFile) throws BadResponseException, IOException {

        final String filePath = filePathForDownloading(cloudItemId);

        checkNotNull(targetFile);
        checkNotNull(filePath);

        mSoundStateManager.setSoundState(SoundFileState.DOWNLOADING_NOW);

        mYandexDiskFileDownloader.downloadFile(
                    mResourceKey,
                    filePath,
                    targetFile);

        return targetFile;
    }

    public String getSoundDownloadingURL(String itemId)  throws BadResponseException, IOException {
        return mYandexDiskFileDownloader.getDownloadLink(mResourceKey, filePathForDownloading(itemId));
    }

    public void putSoundFile(@NonNull String authToken,
                             @NonNull String cloudItemId,
                             @NonNull File sourceFile,
                             boolean overwriteIfExists)
            throws IOException, BadResponseException
    {
        final String remoteFileName = itemId2fileName(cloudItemId);
        final String remoteDirName = remoteDirNameForUploading();

        mYandexDiskFileUploader.uploadFile(authToken, sourceFile,
                remoteDirName, remoteFileName, overwriteIfExists);
    }



    private String filePathForDownloading(String cloudItemId) {
        // Путь должен начинаться с "/"
        return FilesystemConfig.DIRECTORY_SEPARATOR + DirsConfig.SOUND_DIR_NAME +
                FilesystemConfig.DIRECTORY_SEPARATOR + itemId2fileName(cloudItemId);
    }

    private String remoteDirNameForUploading() {
        return mShareName + FilesystemConfig.DIRECTORY_SEPARATOR + DirsConfig.SOUND_DIR_NAME;
    }

    private String itemId2fileName(String itemId) {
        return itemId + FilesystemConfig.EXTENSION_SEPERATOR + RecorderConfig.FILE_EXTENSION;
    }

    private boolean fileExists(String resourceKey, String remoteSoundFilePath) throws IOException, BadResponseException {
        return mYandexDiskFileChecker.fileExists(resourceKey, remoteSoundFilePath);
    }
}
