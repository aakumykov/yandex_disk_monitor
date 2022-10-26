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

    private final RxFileDownloader mRxFileDownloader;

    public FileDownloadingWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
        mRxFileDownloader = RxFileDownloader.createDefault();
    }

    @NonNull @Override
    public Result doWork() {

        final Data inputData = getInputData();
        final String sourceURL = inputData.getString(WorkerDataConstants.SOURCE_URL);

        checkNotNull(sourceURL);

        try {
            final File file = mRxFileDownloader.loadFile(sourceURL).blockingGet();

            final Data outputData = new Data.Builder()
                    .putString(WorkerDataConstants.DOWNLOADED_FILE_PATH, file.getAbsolutePath())
                    .build();

            return Result.success(outputData);
        }
        catch (RuntimeException e) {
            return Result.failure(dataWithString(WorkerDataConstants.ERROR_MSG, ExceptionUtils.getErrorMessage(e)));
        }
    }

    private Data dataWithString(final String key, final String stringValue) {
        return new Data.Builder()
                .putString(key, stringValue)
                .build();
    }
}
