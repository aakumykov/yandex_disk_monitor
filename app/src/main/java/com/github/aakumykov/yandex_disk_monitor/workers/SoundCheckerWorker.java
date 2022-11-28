package com.github.aakumykov.yandex_disk_monitor.workers;

import static com.github.aakumykov.argument_utils.ArgumentUtils.checkNotNull;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.github.aakumykov.yandex_disk_monitor.App;
import com.github.aakumykov.yandex_disk_monitor.app_preferences.AppPreferences;
import com.github.aakumykov.yandex_disk_monitor.config.WorkerDataConfig;
import com.github.aakumykov.yandex_disk_monitor.dagger2.AppComponent;
import com.github.aakumykov.yandex_disk_monitor.data_sources.SoundRemoteDataSource;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;
import com.gitlab.aakumykov.yandex_disk_utils.exceptions.BadResponseException;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

public class SoundCheckerWorker extends Worker {

    private static final String TAG = SoundCheckerWorker.class.getSimpleName();
    private final AppPreferences mAppPreferences;
    private final CloudItemRepository mCloudItemRepository;
    private final SoundRemoteDataSource mSoundRemoteDataSource;

    public SoundCheckerWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);

        final AppComponent appComponent = App.getAppComponentStatic();
        mAppPreferences = appComponent.getAppPreferences();
        mSoundRemoteDataSource = appComponent.getSoundRemoteDataSource();

        mCloudItemRepository = CloudItemRepository.getInstance(context);
    }

    @NonNull @Override
    public Result doWork() {

        final String itemId = getInputData().getString(WorkerDataConfig.ITEM_ID);

        checkNotNull(itemId);

        final String resourceKey = mAppPreferences.getResourceKey();
        if (null == resourceKey) {
            Log.e(TAG, "resourceKey is null");
            return Result.failure();
        }

        mCloudItemRepository.markAsSoundCheckingNow(itemId);

        try {
            TimeUnit.SECONDS.sleep(5);

            if (mSoundRemoteDataSource.fileExists(itemId))
                mCloudItemRepository.markHasRemoteSound(itemId);
            else
                mCloudItemRepository.markHasNoSound(itemId);

            return Result.success();
        }
        catch (InterruptedException e) {
            return Result.retry();
        }
        catch (BadResponseException | IOException e) {
            mCloudItemRepository.markAsSoundCheckingError(itemId, ExceptionUtils.getErrorMessage(e));
            Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
            return Result.failure();
        }
    }
}
