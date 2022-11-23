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
import com.github.aakumykov.yandex_disk_monitor.cloud_adapters.yandex_disk.YandexDiskCloudAdapter;
import com.github.aakumykov.yandex_disk_monitor.cloud_adapters.yandex_disk.YandexDiskRequestParams;
import com.github.aakumykov.yandex_disk_monitor.config.DirsConfig;
import com.github.aakumykov.yandex_disk_monitor.config.RecorderConfig;
import com.github.aakumykov.yandex_disk_monitor.config.WorkerDataConfig;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItemSoundFileInfo;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;
import com.gitlab.aakumykov.rx_file_downloader.RxFileDownloader;
import com.gitlab.aakumykov.yandex_disk_file_checker.BadResponseException;
import com.gitlab.aakumykov.yandex_disk_file_checker.YandexDiskFileChecker;

import java.io.File;
import java.io.IOException;

public class SoundDownloadingWorker extends Worker {

    private static final String TAG = SoundDownloadingWorker.class.getSimpleName();
    private final AppPreferences mAppPreferences;
    private final CloudItemRepository mCloudItemRepository;
    private final YandexDiskFileChecker mYandexDiskFileChecker;
    private final RxFileDownloader mRxFileDownloader;
    private final YandexDiskCloudAdapter mYandexDiskCloudAdapter;
    private final Context mContext;

    public SoundDownloadingWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
        mContext = context;
        mAppPreferences = App.getAppComponentStatic().getAppPreferences();
        mCloudItemRepository = CloudItemRepository.getInstance(context);
        mYandexDiskFileChecker = new YandexDiskFileChecker();
        mRxFileDownloader = RxFileDownloader.createDefault();
        mYandexDiskCloudAdapter = new YandexDiskCloudAdapter();
    }

    public static Data prepareInputData(CloudItemSoundFileInfo cloudItemSoundFileInfo) {

        final String soundFileName = cloudItemSoundFileInfo.id + "." + RecorderConfig.FILE_EXTENSION;

        return new Data.Builder()
                .putString(WorkerDataConfig.ITEM_ID, cloudItemSoundFileInfo.id)
                .putString(WorkerDataConfig.SOUND_FILE_NAME, soundFileName)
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

        final String remoteSoundFilePath = DirsConfig.SOUND_DIR_NAME + "/" + soundFileName;

        mCloudItemRepository.markAsSoundDownloadingBusy(itemId);

        try {
            if (!mYandexDiskFileChecker.fileExists(resourceKey, remoteSoundFilePath)) {
                mCloudItemRepository.markHasNoSound(itemId);
                return Result.success();
            }

            final YandexDiskRequestParams requestParams = new YandexDiskRequestParams(resourceKey, remoteSoundFilePath);

            String soundDownloadLink = mYandexDiskCloudAdapter.getDownloadLink(requestParams).blockingGet();
            if (null == soundDownloadLink) {
                mCloudItemRepository.markAsSoundDownloadingError(itemId, "Download link is null");
                return Result.success();
            }

            final File targetFile = new File(
                    mContext.getCacheDir()+"/"+DirsConfig.SOUND_DIR_NAME,
                    soundFileName);

            mRxFileDownloader.loadFile(soundDownloadLink, targetFile).blockingGet();

            mCloudItemRepository.markAsSoundDownloadingSuccess(itemId, soundFileName);
            return Result.success();
        }
        catch (BadResponseException | IOException e) {
            Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
            mCloudItemRepository.markAsSoundDownloadingError(itemId, ExceptionUtils.getErrorMessage(e));
            return Result.failure();
        }
    }
}
