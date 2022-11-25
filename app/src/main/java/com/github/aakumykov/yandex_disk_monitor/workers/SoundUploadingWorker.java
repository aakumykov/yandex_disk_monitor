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
import com.github.aakumykov.yandex_disk_monitor.config.WorkerDataConfig;
import com.github.aakumykov.yandex_disk_monitor.dagger2.AppComponent;
import com.github.aakumykov.yandex_disk_monitor.data_sources.SoundRemoteDataSource;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;

import java.io.File;

public class SoundUploadingWorker extends Worker {

    private static final String TAG = SoundUploadingWorker.class.getSimpleName();
    private final AppPreferences mAppPreferences;
    private final CloudItemRepository mCloudItemRepository;
    private final SoundRemoteDataSource mSoundRemoteDataSource;

    public SoundUploadingWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);

        final AppComponent appComponent = App.getAppComponentStatic();
        mAppPreferences = appComponent.getAppPreferences();
        mSoundRemoteDataSource = appComponent.getSoundRemoteDataSource();
        mCloudItemRepository = appComponent.getCloudItemRepository();
    }


    public static Data prepareInputData(@NonNull File sourceFile,
                                        @NonNull CloudItem targetCloudItem
    ) {
        return new Data.Builder()
                .putString(WorkerDataConfig.ITEM_ID, targetCloudItem.id)
                .putString(WorkerDataConfig.SOURCE_FILE_PATH, sourceFile.getAbsolutePath())
                .build();
    }


    @NonNull @Override
    public Result doWork() {

        final Data data = getInputData();
        final String itemId = data.getString(WorkerDataConfig.ITEM_ID);
        final String sourceFilePath = data.getString(WorkerDataConfig.SOURCE_FILE_PATH);

        checkNotNull(itemId);
        checkNotNull(sourceFilePath);

        try {
            final String authToken = mAppPreferences.getYandexAuthToken();
            checkNotNull(authToken);

            mCloudItemRepository.markAsSoundUploadingBusy(itemId);

            mSoundRemoteDataSource.putSoundFile(
                    authToken,
                    itemId,
                    new File(sourceFilePath),
                    true);

            mCloudItemRepository.markAsSoundUploadingSuccess(itemId);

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
