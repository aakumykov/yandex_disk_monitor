package com.github.aakumykov.yandex_disk_monitor.workers;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Data;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.github.aakumykov.yandex_disk_monitor.config.CacheConfig;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.repository.file_repository.PreviewFileRepository;

import java.io.File;

public class FileSavingWorker extends Worker {

    // TODO: выделить репозиторий для доступа только к нужным свойствам.
    private final CloudItemRepository mCloudItemRepository;

    private final PreviewFileRepository mPreviewFileRepository;


    public FileSavingWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);

        // TODO: какой-нибудь SystemConfigProvider...
        final File previewDir = new File(context.getCacheDir(), CacheConfig.PREVIEW_DIR_NAME);

        mCloudItemRepository = CloudItemRepository.getInstance(context);
        mPreviewFileRepository = PreviewFileRepository.getInstance(previewDir);

        throw new RuntimeException("Пока не задействован");
    }


    @NonNull @Override
    public Result doWork() {
        final Data inputData = getInputData();
        final String filePath = inputData.getString(WorkerConstants.OUTPUT_DOWNLOADED_FILE_PATH);
        return Result.success();
    }

}
