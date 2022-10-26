package com.github.aakumykov.yandex_disk_monitor.workers;

import static com.github.aakumykov.argument_utils.ArgumentUtils.checkNotNull;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.work.Data;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.github.aakumykov.yandex_disk_monitor.enums.OpState;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.utils.WorkerDataHelper;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;
import com.gitlab.aakumykov.rx_file_downloader.RxFileDownloader;

import java.io.File;

public class PreviewDownloadingWorker extends Worker {

    private static final String TAG = PreviewDownloadingWorker.class.getSimpleName();
    private final CloudItemRepository mCloudItemRepository;
    private final RxFileDownloader mRxFileDownloader;

    public PreviewDownloadingWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);

        mCloudItemRepository = CloudItemRepository.getInstance(context);
        mRxFileDownloader = RxFileDownloader.createDefault();
    }

    @NonNull @Override
    public Result doWork() {

        final Data inputData = getInputData();
        final String cloudItemName = inputData.getString(WorkerDataConstants.CLOUD_ITEM_NAME);
        final String sourceURL = inputData.getString(WorkerDataConstants.SOURCE_URL);

        checkNotNull(cloudItemName);
        checkNotNull(sourceURL);

        try {
            mCloudItemRepository.setPreviewState(cloudItemName, OpState.BUSY);

            final File file = mRxFileDownloader.loadFile(sourceURL).blockingGet();
            mCloudItemRepository.setPreviewFilePath(cloudItemName, file.getAbsolutePath());
            mCloudItemRepository.setPreviewState(cloudItemName, OpState.SUCCESS);

            return Result.success();

        } catch (Exception e) {
            mCloudItemRepository.markPreviewAsError(cloudItemName, ExceptionUtils.getErrorMessage(e));
            mCloudItemRepository.setPreviewState(cloudItemName, OpState.ERROR);

            Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
            return Result.failure(WorkerDataHelper.error(ExceptionUtils.getErrorMessage(e)));
        }
    }
}
