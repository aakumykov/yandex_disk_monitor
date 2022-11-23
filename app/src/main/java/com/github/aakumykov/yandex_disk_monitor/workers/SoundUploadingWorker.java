package com.github.aakumykov.yandex_disk_monitor.workers;

import static com.github.aakumykov.argument_utils.ArgumentUtils.checkNotNull;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.work.Data;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.github.aakumykov.yandex_disk_monitor.config.DirsConfig;
import com.github.aakumykov.yandex_disk_monitor.config.RecorderConfig;
import com.github.aakumykov.yandex_disk_monitor.config.WorkerDataConfig;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;
import com.gitlab.aakumykov.yandex_disk_file_uploader.YandexDiskFileUploader;

import java.io.File;

public class SoundUploadingWorker extends Worker {

    private static final String TAG = SoundUploadingWorker.class.getSimpleName();
    // TODO: выделенный интерфейс для манипуляций только звуковыми свойствами.
    private final CloudItemRepository mCloudItemRepository;
    private final YandexDiskFileUploader mYandexDiskFileUploader;

    public SoundUploadingWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
        mCloudItemRepository = CloudItemRepository.getInstance(context);
        mYandexDiskFileUploader = new YandexDiskFileUploader();
    }


    public static Data prepareInputData(@NonNull String authToken,
                                        @NonNull File sourceFile,
                                        @NonNull CloudItem targetCloudItem
    ) {
        final String remoteFileName = targetCloudItem.id + "." + RecorderConfig.FILE_EXTENSION;
        final String remoteDirName = DirsConfig.REMOTE_SOUND_DIR_NAME;

        return new Data.Builder()
                .putString(WorkerDataConfig.AUTH_TOKEN, authToken)
                .putString(WorkerDataConfig.ITEM_ID, targetCloudItem.id)
                .putString(WorkerDataConfig.SOURCE_FILE_PATH, sourceFile.getAbsolutePath())
                .putString(WorkerDataConfig.REMOTE_DIR_NAME, remoteDirName)
                .putString(WorkerDataConfig.REMOTE_FILE_NAME, remoteFileName)
                .build();
    }


    @NonNull @Override
    public Result doWork() {

        final Data data = getInputData();
        final String authToken = data.getString(WorkerDataConfig.AUTH_TOKEN);
        final String itemId = data.getString(WorkerDataConfig.ITEM_ID);
        final String sourceFilePath = data.getString(WorkerDataConfig.SOURCE_FILE_PATH);
        final String remoteDirName = data.getString(WorkerDataConfig.REMOTE_DIR_NAME);
        final String remoteFileName = data.getString(WorkerDataConfig.REMOTE_FILE_NAME);

        try {
            checkNotNull(authToken);
            checkNotNull(itemId);
            checkNotNull(sourceFilePath);
            checkNotNull(remoteDirName);
            checkNotNull(remoteFileName);

            mCloudItemRepository.markAsSoundUploadingBusy(itemId);

            mYandexDiskFileUploader.uploadFile(
                    authToken,
                    new File(sourceFilePath),
                    remoteDirName,
                    remoteFileName,
                    true);

            mCloudItemRepository.markAsSoundUploadingSuccess(itemId, remoteFileName);

            return Result.success();
        }
        catch (Exception e) {

            mCloudItemRepository.markAsSoundUploadingError(itemId, ExceptionUtils.getErrorMessage(e));

            Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);

            Data errorData = new Data.Builder()
                    .putString(WorkerDataConfig.ERROR_MSG, ExceptionUtils.getErrorMessage(e))
//                    .putStringArray(WorkerDataConfig.STACK_TRACE, exception2stackTraceArray(e))
                    .build();

            return Result.failure(errorData);
        }
    }
}
