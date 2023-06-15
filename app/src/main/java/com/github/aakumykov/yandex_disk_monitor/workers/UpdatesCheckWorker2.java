package com.github.aakumykov.yandex_disk_monitor.workers;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.work.Data;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.github.aakumykov.yandex_disk_client.CloudClient;
import com.github.aakumykov.yandex_disk_client.YandexDiskCloudClient;
import com.github.aakumykov.yandex_disk_monitor.App;
import com.github.aakumykov.yandex_disk_monitor.config.LimitsConfig;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;

import java.io.IOException;
import java.util.List;

public class UpdatesCheckWorker2 extends Worker {

    private static final String TAG = UpdatesCheckWorker2.class.getSimpleName();
    private static final String KEY_SORTING_MODE = "SORTING_MODE";
    private static final String KEY_LOAD_OFFSET = "LOAD_OFFSET";
    private static final String KEY_RECEIVED_LIST_SIZE = "RECEIVED_LIST_SIZE";
    private static final String KEY_ERROR_MESSAGE = "ERROR_MESSAGE";

    @Nullable private final YandexDiskCloudClient<CloudItem> mYandexDiskClient;
    private final CloudItemRepository mCloudItemRepository;


    public UpdatesCheckWorker2(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);

        final String publicResourceKey = App.preferences().getResourceKey();

        if (null == publicResourceKey) {
            Log.e(TAG, "Public resource key is null");
            mYandexDiskClient = null;
            mCloudItemRepository = null;
            return;
        }

        mYandexDiskClient = new MyYandexDiskClient(publicResourceKey);

        mCloudItemRepository = App.getAppComponentStatic().getCloudItemRepository();
    }


    @NonNull @Override
    public Result doWork() {

        if (null == mYandexDiskClient)
            throw new IllegalStateException("YandexDiskCloudClient is null");

        final Data inputData = getInputData();
        final CloudClient.SortingMode sortingMode = CloudClient.SortingMode.valueOf(inputData.getString(KEY_SORTING_MODE));
        final int loadOffset = inputData.getInt(KEY_LOAD_OFFSET, -1);

        try {
            List<CloudItem> list = mYandexDiskClient.getItemsList(null, sortingMode, loadOffset, LimitsConfig.CHECK_FOR_UPDATES_LOADING_PORTION_SIZE);
            mCloudItemRepository.addList(list);
            return Result.success(successOutputData(list.size()));
        }
        catch (CloudClient.CloudClientException | IOException e) {
            final String errorMsg = ExceptionUtils.getErrorMessage(e);
            Log.e(TAG, errorMsg, e);
            return Result.failure(failedOutputData(e));
        }
    }


    private Data successOutputData(int receivedListSize) {
        return new Data.Builder()
                .putInt(KEY_RECEIVED_LIST_SIZE, receivedListSize)
                .build();
    }

    private Data failedOutputData(Exception e) {
        return new Data.Builder()
                .putString(KEY_ERROR_MESSAGE, ExceptionUtils.getErrorMessage(e))
                .build();
    }
}
