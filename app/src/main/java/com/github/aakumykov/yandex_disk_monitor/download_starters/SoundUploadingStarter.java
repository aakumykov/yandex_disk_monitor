package com.github.aakumykov.yandex_disk_monitor.download_starters;

import androidx.annotation.NonNull;
import androidx.work.Data;
import androidx.work.ExistingWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.workers.SoundUploadingWorker;

import java.io.File;

public class SoundUploadingStarter {

    public final static String SOUND_UPLOADING_TAG = "SOUND_UPLOADING";
    private final WorkManager mWorkManager;

    public SoundUploadingStarter(WorkManager workManager) {
        mWorkManager = workManager;
    }

    public void uploadSoundForItem(@NonNull String authToken,
                                   @NonNull File soundFile, @NonNull CloudItem cloudItem) {

        final Data inputData = SoundUploadingWorker.prepareInputData(authToken, soundFile, cloudItem);

        final OneTimeWorkRequest soundFileUploadRequest = new OneTimeWorkRequest
                .Builder(SoundUploadingWorker.class)
                .setInputData(inputData)
                .addTag(SOUND_UPLOADING_TAG)
                .build();

        mWorkManager.enqueueUniqueWork(
                cloudItem.id,
                ExistingWorkPolicy.KEEP,
                soundFileUploadRequest
        );
    }
}
