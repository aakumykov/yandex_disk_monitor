package com.github.aakumykov.yandex_disk_monitor.workers;

import static com.github.aakumykov.argument_utils.ArgumentUtils.checkNotNull;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Data;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.github.aakumykov.yandex_disk_monitor.config.CacheConfig;
import com.github.aakumykov.yandex_disk_monitor.repository.file_repository.PreviewFileRepository;
import com.github.aakumykov.yandex_disk_monitor.utils.WorkerDataHelper;

import java.io.File;

public class FileSavingWorker extends Worker {

    private static final String TAG = FileSavingWorker.class.getSimpleName();
    // TODO: выделить репозиторий для доступа только к нужным свойствам.
    private final PreviewFileRepository mPreviewFileRepository;


    public FileSavingWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);

        // TODO: какой-нибудь SystemConfigProvider...
        final File previewDir = new File(context.getCacheDir(), CacheConfig.PREVIEW_DIR_NAME);

        mPreviewFileRepository = PreviewFileRepository.getInstance(previewDir);

        throw new RuntimeException("Пока не задействован");
    }


    @NonNull @Override
    public Result doWork() {

        final Data inputData = getInputData();

        final String downloadedFilePath = inputData.getString(WorkerDataConstants.DOWNLOADED_FILE_PATH);
        final String targetFileName = inputData.getString(WorkerDataConstants.TARGET_FILE_NAME);

        checkNotNull(downloadedFilePath);
        checkNotNull(targetFileName);

        final File targetFile = mPreviewFileRepository.putFile(new File(downloadedFilePath), targetFileName);

        if (null == targetFile)
            return Result.failure(WorkerDataHelper.error("Target file is null"));

        return Result.success(WorkerDataHelper.string(
                WorkerDataConstants.FILE_PATH,
                targetFile.getAbsolutePath()
        ));
    }

}
