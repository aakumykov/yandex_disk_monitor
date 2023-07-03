package com.github.aakumykov.yandex_disk_monitor.workers;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.github.aakumykov.yandex_disk_client.CloudClient;
import com.github.aakumykov.yandex_disk_monitor.App;
import com.github.aakumykov.yandex_disk_monitor.NewItemsNotificationHelper;
import com.github.aakumykov.yandex_disk_monitor.activities.MainActivity;
import com.github.aakumykov.yandex_disk_monitor.activities.NewItemsNotificationChannelHelper;
import com.github.aakumykov.yandex_disk_monitor.utils.WorkerDataHelper;
import com.github.aakumykov.yandex_disk_monitor.view_models.NewItemsCloudFetcher;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;

import java.io.IOException;
import java.util.UUID;

public class UpdatesCheckWorkerNew extends Worker {

    public static final String TAG = UpdatesCheckWorkerNew.class.getSimpleName();
    private final NewItemsCloudFetcher mNewItemsCloudFetcher;
    private final Context mContext;
    private final String mUpdateCheckingId;

    public UpdatesCheckWorkerNew(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
        mUpdateCheckingId = UUID.randomUUID().toString();
        mContext = context;
        mNewItemsCloudFetcher = App.getAppComponentStatic()
                .getNewItemsCloudFetcherFactory()
                .create(mUpdateCheckingId);
    }

    @NonNull @Override
    public Result doWork() {
        try {
            final Integer newItemsCount = mNewItemsCloudFetcher.fetchNewItems();

            if (newItemsCount > 0)
                showNewItemsNotification(newItemsCount);

            return Result.success();
        }
        catch (IOException | CloudClient.CloudClientException e) {
            final String errorMsg = ExceptionUtils.getErrorMessage(e);
            Log.e(TAG, errorMsg, e);
            return Result.failure(WorkerDataHelper.error(errorMsg));
        }
    }

    private void showNewItemsNotification(Integer newItemsCount) {

        NewItemsNotificationChannelHelper.createNotificationChannel(mContext);

        NewItemsNotificationHelper.create(mContext, MainActivity.class)
                .showNotification(newItemsCount, mUpdateCheckingId);
    }
}
