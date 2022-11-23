package com.github.aakumykov.yandex_disk_monitor.workers;

import static com.github.aakumykov.argument_utils.ArgumentUtils.checkNotNull;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.work.Data;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.github.aakumykov.yandex_disk_monitor.App;
import com.github.aakumykov.yandex_disk_monitor.app_preferences.AppPreferences;
import com.github.aakumykov.yandex_disk_monitor.config.DirsConfig;
import com.github.aakumykov.yandex_disk_monitor.config.WorkerDataConfig;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItemSoundFileInfo;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.gitlab.aakumykov.rx_file_downloader.RxFileDownloader;
import com.gitlab.aakumykov.yandex_disk_file_checker.YandexDiskFileChecker;

public class SoundDownloadingWorker extends Worker {

    private static final String TAG = SoundDownloadingWorker.class.getSimpleName();
    private final AppPreferences mAppPreferences;
    private final CloudItemRepository mCloudItemRepository;
    private final YandexDiskFileChecker mYandexDiskFileChecker;
    private final RxFileDownloader mRxFileDownloader;

    public SoundDownloadingWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
        mAppPreferences = App.getAppComponentStatic().getAppPreferences();
        mCloudItemRepository = CloudItemRepository.getInstance(context);
        mYandexDiskFileChecker = new YandexDiskFileChecker();
        mRxFileDownloader = RxFileDownloader.createDefault();
    }

    public static Data prepareInputData(CloudItemSoundFileInfo cloudItemSoundFileInfo) {
        return new Data.Builder()
                .putString(WorkerDataConfig.ITEM_ID, cloudItemSoundFileInfo.id)
                .putString(WorkerDataConfig.SOUND_FILE_NAME, cloudItemSoundFileInfo.getSoundFileName())
                .build();
    }

    @NonNull @Override
    public Result doWork() {

        final Data inputData = getInputData();
        final String itemId = inputData.getString(WorkerDataConfig.ITEM_ID);
        final String soundFileName = inputData.getString(WorkerDataConfig.SOUND_FILE_NAME);

        checkNotNull(itemId);
        checkNotNull(soundFileName);

        final String resourceKey = mAppPreferences.getResourceKey();
        if (null == resourceKey) {
            Log.e(TAG, "resourceKey is null");
            return Result.failure();
        }

        final String remoteSoundFilePath = DirsConfig.REMOTE_SOUND_DIR_NAME + "/" + soundFileName;

        mCloudItemRepository.markAsSoundDownloadingBusy(itemId);

//        try {
//            if (!mYandexDiskFileChecker.fileExists(resourceKey, remoteSoundFilePath)) {
                mCloudItemRepository.markHasNoSound(itemId);
                return Result.success();
//            }

            /*return Result.success();
        }
        catch (BadResponseException | IOException e) {
            Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
            return Result.failure();
        }*/
    }
}
