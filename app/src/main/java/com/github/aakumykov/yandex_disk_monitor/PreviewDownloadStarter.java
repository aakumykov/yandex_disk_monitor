package com.github.aakumykov.yandex_disk_monitor;

import androidx.annotation.NonNull;
import androidx.work.Data;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import com.github.aakumykov.yandex_disk_monitor.enums.OpState;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.repository.file_repository.PreviewFileRepository;
import com.github.aakumykov.yandex_disk_monitor.workers.FileDownloadingWorker;
import com.github.aakumykov.yandex_disk_monitor.workers.WorkerConstants;

import java.io.File;

public class PreviewDownloadStarter {

    public final static String PREVIEW_DOWNLOADING_TAG = "PREVIEW_DOWNLOADING";
    public final static String PREVIEW_SAVING_TAG = "PREVIEW_SAVING";
    private final WorkManager mWorkManager;
    private final PreviewFileRepository mPreviewFileRepository;

    public PreviewDownloadStarter(WorkManager workManager, PreviewFileRepository previewFileRepository) {
        mWorkManager = workManager;
        mPreviewFileRepository = previewFileRepository;
    }

    public void loadPreviewFor(@NonNull CloudItem cloudItem) {

        if (OpState.isBusy(cloudItem.getPreviewState()))
            return;

        if (null == cloudItem.previewURL)
            return;

        final File previewFile = mPreviewFileRepository.fileFor(cloudItem.fileName);

        final Data inputData = new Data.Builder()
                .putString(WorkerConstants.INPUT_SOURCE_URL, cloudItem.previewURL)
                .putString(WorkerConstants.INPUT_TARGET_FILE_PATH, previewFile.getAbsolutePath())
                .build();

        final OneTimeWorkRequest previewDownload = new OneTimeWorkRequest
                .Builder(FileDownloadingWorker.class)
                .setInputData(inputData)
                .addTag(PREVIEW_DOWNLOADING_TAG)
                .build();

        /*final OneTimeWorkRequest previewFileSave = new OneTimeWorkRequest
                .Builder(FileSavingWorker.class)
                .addTag(PREVIEW_SAVING_TAG)
                .build();*/

        mWorkManager
                .beginWith(previewDownload)
//                .then(previewFileSave)
                .enqueue();
    }
}
