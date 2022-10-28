package com.github.aakumykov.yandex_disk_monitor.workers;

import static com.github.aakumykov.argument_utils.ArgumentUtils.checkNotNull;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.work.Data;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.github.aakumykov.yandex_disk_monitor.config.DirsConfig;
import com.github.aakumykov.yandex_disk_monitor.constants.WorkerDataConstants;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.repository.file_repository.ImageFileRepository;
import com.github.aakumykov.yandex_disk_monitor.utils.WorkerDataHelper;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;
import com.gitlab.aakumykov.rx_file_downloader.RxFileDownloader;

import java.io.File;

public class ImageDownloadingWorker extends Worker {

    private static final String TAG = ImageDownloadingWorker.class.getSimpleName();
    private final CloudItemRepository mCloudItemRepository;
    private final ImageFileRepository mImageFileRepository;
    private final RxFileDownloader mRxFileDownloader;

    public ImageDownloadingWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);

        final File imageFilesDir = new File(context.getCacheDir(), DirsConfig.IMAGE_DIR_NAME);

        mCloudItemRepository = CloudItemRepository.getInstance(context);
        mImageFileRepository = new ImageFileRepository(imageFilesDir);
        mRxFileDownloader = RxFileDownloader.createDefault();
    }

    @NonNull @Override
    public Result doWork() {

        final Data inputData = getInputData();
        final String itemName = inputData.getString(WorkerDataConstants.ITEM_NAME);
        final String sourceURL = inputData.getString(WorkerDataConstants.SOURCE_URL);
        final String targetFileName = inputData.getString(WorkerDataConstants.FILE_NAME);

        checkNotNull(itemName);
        checkNotNull(sourceURL);
        checkNotNull(targetFileName);

        mCloudItemRepository.markAsImageLoadingBusy(itemName);

        try {
            final File loadedFile = mRxFileDownloader.loadFile(sourceURL).blockingGet();
            final File savedFile = mImageFileRepository.putFile(loadedFile, targetFileName);
            if (null == savedFile)
                throw new RuntimeException("Saved file is null");
            mCloudItemRepository.markAsImageLoadingSuccess(itemName, savedFile);
            return Result.success();

        } catch (RuntimeException e) {
            final String errorMsg = ExceptionUtils.getErrorMessage(e);
            mCloudItemRepository.markAsImageLoadingError(itemName, errorMsg);
            Log.e(TAG, errorMsg, e);
            return Result.failure(WorkerDataHelper.error(errorMsg));
        }
    }
}
