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
import com.github.aakumykov.yandex_disk_monitor.data_sources.SoundLocalDataSource;
import com.github.aakumykov.yandex_disk_monitor.data_sources.SoundRemoteDataSource;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;
import com.gitlab.aakumykov.yandex_disk_utils.exceptions.BadResponseException;

import java.io.File;
import java.io.IOException;

public class SoundDownloadingWorker extends Worker {

    private static final String TAG = SoundDownloadingWorker.class.getSimpleName();
    private final AppPreferences mAppPreferences;
    private final CloudItemRepository mCloudItemRepository;
    private final SoundRemoteDataSource mSoundRemoteDataSource;
    private final SoundLocalDataSource mSoundLocalDataSource;
    private final Context mContext;

    public SoundDownloadingWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
        mContext = context;

        final AppComponent appComponent = App.getAppComponentStatic();
        mAppPreferences = appComponent.getAppPreferences();
        mSoundRemoteDataSource = appComponent.getSoundRemoteDataSource();
        mSoundLocalDataSource = appComponent.getSoundLocalDataSource();

        mCloudItemRepository = CloudItemRepository.getInstance(context);
    }

    @NonNull @Override
    public Result doWork() {

        final Data inputData = getInputData();
        final String itemName = inputData.getString(WorkerDataConfig.ITEM_NAME);
        final String itemId = inputData.getString(WorkerDataConfig.ITEM_ID);

        checkNotNull(itemId);

        final String resourceKey = mAppPreferences.getResourceKey();
        if (null == resourceKey) {
            Log.e(TAG, "resourceKey is null");
            return Result.failure();
        }

        mCloudItemRepository.markAsSoundDownloadingBusy(itemId);

        try {
            if (!mSoundRemoteDataSource.fileExists(itemId)) {
                mCloudItemRepository.markHasNoSound(itemId);
                return Result.success();
            }

            final File targetFile = mSoundLocalDataSource.fileFor(itemId);
            File soundFile = mSoundRemoteDataSource.getSoundFile(itemId, targetFile);

            mCloudItemRepository.markAsSoundDownloadingSuccess(itemId, soundFile.getAbsolutePath());
            return Result.success();
        }
        catch (BadResponseException | IOException e) {
            mCloudItemRepository.markAsSoundDownloadingError(itemId, ExceptionUtils.getErrorMessage(e));
            Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
            return Result.failure();
        }
    }
}
