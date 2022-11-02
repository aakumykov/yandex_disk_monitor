package com.github.aakumykov.yandex_disk_monitor.workers;

import static com.github.aakumykov.argument_utils.ArgumentUtils.checkNotNull;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.work.Data;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.github.aakumykov.yandex_disk_monitor.cloud_adapters.CloudAdapter;
import com.github.aakumykov.yandex_disk_monitor.cloud_adapters.yandex_disk.YandexDiskCloudAdapter;
import com.github.aakumykov.yandex_disk_monitor.cloud_adapters.yandex_disk.YandexDiskRequestParams;
import com.github.aakumykov.yandex_disk_monitor.constants.WorkerDataConstants;
import com.github.aakumykov.yandex_disk_monitor.enums.OpState;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.utils.WorkerDataHelper;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;
import com.yandex.disk.rest.json.Resource;

public class DownloadLinkDownloadingWorker extends Worker {

    private static final String TAG = DownloadLinkDownloadingWorker.class.getSimpleName();
    private final CloudItemRepository mCloudItemRepository;
    private final CloudAdapter<Resource> mYandexDiskCloudAdapter;

    public DownloadLinkDownloadingWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);

        mCloudItemRepository = CloudItemRepository.getInstance(context);
        mYandexDiskCloudAdapter = new YandexDiskCloudAdapter();
    }

    @NonNull @Override
    public Result doWork() {

        final Data inputData = getInputData();

        final String itemName = inputData.getString(WorkerDataConstants.ITEM_NAME);
        final String resourceKey = inputData.getString(WorkerDataConstants.RESOURCE_KEY);
        final String resourcePath = inputData.getString(WorkerDataConstants.RESOURCE_PATH);

        checkNotNull(itemName);
        checkNotNull(resourceKey);
        checkNotNull(resourcePath);

        final YandexDiskRequestParams yandexDiskRequestParams =
                new YandexDiskRequestParams(resourceKey, resourcePath);

        try {
            mCloudItemRepository.setDownloadLinkState(itemName, OpState.BUSY);

            final String downloadLink = mYandexDiskCloudAdapter.getDownloadLink(yandexDiskRequestParams).blockingGet();

            if (null != downloadLink) {
                mCloudItemRepository.setDownloadLink(itemName, downloadLink);
                mCloudItemRepository.setDownloadLinkState(itemName, OpState.SUCCESS);
                return Result.success();
            }
            else
                throw new RuntimeException("Download link is null");
        }
        catch (RuntimeException e) {

            Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
            Log.d(TAG, "YandexDiskRequestParams: "+yandexDiskRequestParams);

            final String errorMsg = ExceptionUtils.getErrorMessage(e);

            mCloudItemRepository.setDownloadLinkError(itemName, errorMsg);
            mCloudItemRepository.setDownloadLinkState(itemName, OpState.ERROR);

            return Result.failure(WorkerDataHelper.error(errorMsg));
        }
    }

}
