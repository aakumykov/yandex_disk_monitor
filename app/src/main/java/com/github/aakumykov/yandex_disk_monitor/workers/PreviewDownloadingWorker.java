package com.github.aakumykov.yandex_disk_monitor.workers;

import static com.github.aakumykov.argument_utils.ArgumentUtils.checkNotNull;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.work.Data;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.github.aakumykov.okhttp_file_downloader.FileDownloader;
import com.github.aakumykov.okhttp_file_downloader.OkHttpFileDownloader;
import com.github.aakumykov.yandex_disk_monitor.config.DirsConfig;
import com.github.aakumykov.yandex_disk_monitor.config.WorkerDataConfig;
import com.github.aakumykov.yandex_disk_monitor.enums.OpState;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.repository.file_repository.PreviewFileRepository;
import com.github.aakumykov.yandex_disk_monitor.utils.WorkerDataHelper;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;

import java.io.File;

public class PreviewDownloadingWorker extends Worker {

    private static final String TAG = PreviewDownloadingWorker.class.getSimpleName();
    private final CloudItemRepository mCloudItemRepository;
    private final FileDownloader mFileDownloader;
    private final PreviewFileRepository mPreviewFileRepository;

    public PreviewDownloadingWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);

        final File previewDir = new File(context.getCacheDir(), DirsConfig.PREVIEW_DIR_NAME);

        mCloudItemRepository = CloudItemRepository.getInstance(context);
        mFileDownloader = OkHttpFileDownloader.create();
        mPreviewFileRepository = new PreviewFileRepository(previewDir);
    }

    @NonNull @Override
    public Result doWork() {

        final Data inputData = getInputData();
        final String cloudItemName = inputData.getString(WorkerDataConfig.ITEM_NAME);
        final String itemId = inputData.getString(WorkerDataConfig.ITEM_ID);
        final String sourceURL = inputData.getString(WorkerDataConfig.SOURCE_URL);

        try {
            checkNotNull(cloudItemName);
            checkNotNull(itemId);
            checkNotNull(sourceURL);

            mCloudItemRepository.setPreviewState(cloudItemName, OpState.BUSY);

            final File downloadedFile = mFileDownloader.download(sourceURL);
            final File savedPreviewFile = mPreviewFileRepository.putFile(downloadedFile, cloudItemName);

            mCloudItemRepository.markPreviewAsSuccess(cloudItemName, savedPreviewFile.getAbsolutePath());

            return Result.success();

        } catch (Exception e) {
            mCloudItemRepository.markPreviewAsError(cloudItemName, ExceptionUtils.getErrorMessage(e));

            Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);

            return Result.failure(WorkerDataHelper.error(ExceptionUtils.getErrorMessage(e)));
        }
    }
}
