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
import com.github.aakumykov.okhttp_file_downloader.exceptions.BadResponseException;
import com.github.aakumykov.okhttp_file_downloader.exceptions.EmptyBodyException;
import com.github.aakumykov.yandex_disk_monitor.config.DirsConfig;
import com.github.aakumykov.yandex_disk_monitor.config.WorkerDataConfig;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.repository.file_repository.ImageFileRepository;
import com.github.aakumykov.yandex_disk_monitor.utils.WorkerDataHelper;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;

import java.io.File;
import java.io.IOException;

public class ImageDownloadingWorker extends Worker {

    public static final String KEY_ITEM_NAME = "ITEM_NAME";
    private static final String TAG = ImageDownloadingWorker.class.getSimpleName();
    private final CloudItemRepository mCloudItemRepository;
    private final ImageFileRepository mImageFileRepository;
    private final FileDownloader mFileDownloader;

    public ImageDownloadingWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);

        mCloudItemRepository = CloudItemRepository.getInstance(context);

        final File imageFilesDir = new File(context.getCacheDir(), DirsConfig.IMAGES_DIR_NAME);
        mImageFileRepository = new ImageFileRepository(imageFilesDir);

        mFileDownloader = OkHttpFileDownloader.create();
    }

    @NonNull @Override
    public Result doWork() {

        final Data inputData = getInputData();
        final String itemName = inputData.getString(WorkerDataConfig.ITEM_NAME);
        final String sourceURL = inputData.getString(WorkerDataConfig.SOURCE_URL);
        final String targetFileName = inputData.getString(WorkerDataConfig.TARGET_FILE_PATH);

        checkNotNull(itemName);
        checkNotNull(sourceURL);
        checkNotNull(targetFileName);

        mCloudItemRepository.markAsImageLoadingBusy(itemName);

        try {
            final File loadedFile = mFileDownloader.download(sourceURL);
            final File savedFile = mImageFileRepository.putFile(loadedFile, targetFileName);
            mCloudItemRepository.markAsImageLoadingSuccess(itemName, savedFile);
            final Data outputData = new Data.Builder()
                    .putString(KEY_ITEM_NAME, itemName)
                    .build();
            return Result.success(outputData);
        }
        catch (EmptyBodyException | IOException e) {
            final String errorMsg = ExceptionUtils.getErrorMessage(e);

            mCloudItemRepository.markAsImageLoadingError(itemName, errorMsg);

            Log.e(TAG, errorMsg, e);

            return Result.failure(WorkerDataHelper.error(errorMsg));
        }
        catch (BadResponseException e) {
            final String errorMsg = ExceptionUtils.getErrorMessage(e);
            final String requestURL =  "Request URL: "+e.getRequestURL();

            mCloudItemRepository.markAsImageLoadingError(itemName, errorMsg);

            Log.e(TAG, errorMsg, e);
            Log.e(TAG, requestURL);

            return Result.failure(WorkerDataHelper.error(errorMsg));
        }
    }
}
