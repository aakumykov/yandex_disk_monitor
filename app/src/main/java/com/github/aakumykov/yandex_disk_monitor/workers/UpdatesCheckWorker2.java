package com.github.aakumykov.yandex_disk_monitor.workers;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.preference.PreferenceManager;
import androidx.work.Data;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.github.aakumykov.yandex_disk_monitor.app_preferences.AppPreferences;
import com.github.aakumykov.yandex_disk_monitor.app_preferences.SharedAppPreferences;
import com.github.aakumykov.yandex_disk_monitor.cloud_adapters.yandex_disk.YandexDiskCloudAdapter;
import com.github.aakumykov.yandex_disk_monitor.cloud_adapters.yandex_disk.YandexDiskRequestParams;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.utils.WorkerDataHelper;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;

import java.util.List;

public class UpdatesCheckWorker2 extends Worker {

    private static final String TAG = UpdatesCheckWorker2.class.getSimpleName();
    private final AppPreferences mAppPreferences;
    private final CloudItemRepository mCloudItemRepository;
    private final YandexDiskCloudAdapter mYandexDiskCloudAdapter;

    public UpdatesCheckWorker2(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);

        mAppPreferences = new SharedAppPreferences(context.getResources(), PreferenceManager.getDefaultSharedPreferences(context));
        mCloudItemRepository = CloudItemRepository.getInstance(context);
        mYandexDiskCloudAdapter = new YandexDiskCloudAdapter();
    }

    @NonNull @Override
    public Result doWork() {

        final String resourceKey = mAppPreferences.getResourceKey();
        assert null != resourceKey;

        final int offset = mCloudItemRepository.getExistingItemsCount();
        assert offset > 0;

        final YandexDiskRequestParams requestParams = new YandexDiskRequestParams(resourceKey, null);

        try {
            List<CloudItem> cloudItemList = mYandexDiskCloudAdapter.getListFromOffset(requestParams, offset).blockingGet();
            mCloudItemRepository.addList(cloudItemList);

            final Data outputData = new Data.Builder()
                    .putInt(WorkerDataConstants.ITEMS_COUNT, cloudItemList.size())
                    .build();

            return Result.success(outputData);

        } catch (RuntimeException e) {
            Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
            return Result.failure(WorkerDataHelper.error(ExceptionUtils.getErrorMessage(e)));
        }
    }
}
