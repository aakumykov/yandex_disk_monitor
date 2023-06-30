package com.github.aakumykov.yandex_disk_monitor.workers;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.work.Data;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.github.aakumykov.yandex_disk_client.CloudClient;
import com.github.aakumykov.yandex_disk_monitor.App;
import com.github.aakumykov.yandex_disk_monitor.view_models.NewItemsCloudFetcher;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;

import java.io.IOException;

public class CheckForUpdatesWorker extends Worker {

    public static final String TAG = CheckForUpdatesWorker.class.getSimpleName();
    public static final String KEY_NEW_ITEMS_COUNT = "NEW_ITEMS_COUNT";
    private final NewItemsCloudFetcher mNewItemsCloudFetcher;

    public CheckForUpdatesWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
        mNewItemsCloudFetcher = App.getAppComponentStatic().getNewItemsCloudFetcher();
    }

    @NonNull @Override
    public Result doWork() {
        try {
            final Integer newItemsCount = mNewItemsCloudFetcher.fetchNewItems();
            final Data data = new Data.Builder()
                    .putInt(KEY_NEW_ITEMS_COUNT, newItemsCount)
                    .build();
            return Result.success(data);
        }
        catch (IOException | CloudClient.CloudClientException e) {
            final String errorMsg = ExceptionUtils.getErrorMessage(e);
            Log.e(TAG, errorMsg, e);
            return Result.retry();
        }
    }
}
