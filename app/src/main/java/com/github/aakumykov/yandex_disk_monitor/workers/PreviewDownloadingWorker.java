package com.github.aakumykov.yandex_disk_monitor.workers;

import static com.github.aakumykov.argument_utils.ArgumentUtils.checkNotNull;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.work.Data;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.github.aakumykov.yandex_disk_monitor.config.CacheConfig;
import com.github.aakumykov.yandex_disk_monitor.constants.WorkerDataConstants;
import com.github.aakumykov.yandex_disk_monitor.enums.OpState;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.repository.file_repository.PreviewFileRepository;
import com.github.aakumykov.yandex_disk_monitor.utils.WorkerDataHelper;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;
import com.gitlab.aakumykov.rx_file_downloader.RxFileDownloader;

import java.io.File;

public class PreviewDownloadingWorker extends Worker {

    private static final String TAG = PreviewDownloadingWorker.class.getSimpleName();
    private final CloudItemRepository mCloudItemRepository;
    private final RxFileDownloader mRxFileDownloader;
    private final PreviewFileRepository mPreviewFileRepository;

    public PreviewDownloadingWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);

        mCloudItemRepository = CloudItemRepository.getInstance(context);
        mRxFileDownloader = RxFileDownloader.createDefault();

        final File previewDir = new File(context.getCacheDir(), CacheConfig.PREVIEW_DIR_NAME);
        mPreviewFileRepository = PreviewFileRepository.getInstance(previewDir);
    }

    @NonNull @Override
    public Result doWork() {

        final Data inputData = getInputData();
        final String cloudItemName = inputData.getString(WorkerDataConstants.ITEM_NAME);
        final String itemId = inputData.getString(WorkerDataConstants.ITEM_ID);
        final String sourceURL = inputData.getString(WorkerDataConstants.SOURCE_URL);

        checkNotNull(cloudItemName);
        checkNotNull(itemId);
        checkNotNull(sourceURL);

        try {
            mCloudItemRepository.setPreviewState(cloudItemName, OpState.BUSY);

            final File downloadedFile = mRxFileDownloader.loadFile(sourceURL).blockingGet();
            final File savedPreviewFile = mPreviewFileRepository.putFile(downloadedFile, itemId);

            mCloudItemRepository.setPreviewFilePath(cloudItemName, savedPreviewFile.getAbsolutePath());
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
