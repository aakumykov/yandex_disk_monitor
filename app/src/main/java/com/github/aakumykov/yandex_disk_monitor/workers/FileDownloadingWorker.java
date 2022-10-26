package com.github.aakumykov.yandex_disk_monitor.workers;

import static com.github.aakumykov.argument_utils.ArgumentUtils.checkNotNull;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Data;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;
import com.gitlab.aakumykov.rx_file_downloader.RxFileDownloader;

import java.io.File;

public class FileDownloadingWorker extends Worker {

    public static final String SOURCE_URL = "SOURCE_URL";
    public static final String TARGET_FILE_PATH = "TARGET_FILE_PATH";
    public static final String DOWNLOADED_FILE = "DOWNLOADED_FILE";
    public static final String ERROR_MSG = "ERROR_MSG";

    private static final String TAG = FileDownloadingWorker.class.getSimpleName();
    private final RxFileDownloader mRxFileDownloader;

    public FileDownloadingWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
        mRxFileDownloader = RxFileDownloader.createDefault();
    }

    @NonNull @Override
    public Result doWork() {

        final Data inputData = getInputData();
        final String sourceURL = inputData.getString(SOURCE_URL);
        final String targetFilePath = inputData.getString(TARGET_FILE_PATH);

        checkNotNull(sourceURL);
        checkNotNull(targetFilePath);

        try {
            File file = mRxFileDownloader.loadFile(sourceURL).blockingGet();
            return Result.success(dataWithString(DOWNLOADED_FILE, file.getAbsolutePath()));
        }
        catch (RuntimeException e) {
            return Result.failure(dataWithString(ERROR_MSG, ExceptionUtils.getErrorMessage(e)));
        }
    }

    private Data dataWithString(final String key, final String stringValue) {
        return new Data.Builder()
                .putString(key, stringValue)
                .build();
    }
}
