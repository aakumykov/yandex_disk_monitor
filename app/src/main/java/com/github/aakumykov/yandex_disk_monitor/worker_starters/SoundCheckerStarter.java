package com.github.aakumykov.yandex_disk_monitor.worker_starters;

import androidx.work.Data;
import androidx.work.ExistingWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import com.github.aakumykov.yandex_disk_monitor.config.WorkerDataConfig;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItemSoundFileInfo;
import com.github.aakumykov.yandex_disk_monitor.other.WorkerHelper;
import com.github.aakumykov.yandex_disk_monitor.workers.SoundCheckerWorker;

public class SoundCheckerStarter {

    public final static String TAG = ImageDownloadingStarter.class.getSimpleName();
    private final static String WORKER_TAG = "SOUND_CHECKING";
    private final WorkManager mWorkManager;

    public SoundCheckerStarter(WorkManager workManager) {
        mWorkManager = workManager;
    }

    public void checkSoundExists(CloudItemSoundFileInfo cloudItemSoundFileInfo) {

        final String itemId = cloudItemSoundFileInfo.id;

        final Data inputData = new Data.Builder()
                .putString(WorkerDataConfig.ITEM_ID, itemId)
                .build();

        final OneTimeWorkRequest oneTimeWorkRequest = new OneTimeWorkRequest
                .Builder(SoundCheckerWorker.class)
                .setInputData(inputData)
                .setConstraints(WorkerHelper.networkRequiredConstraint())
                .addTag(WORKER_TAG)
                .build();

        mWorkManager
                .beginUniqueWork(itemId, ExistingWorkPolicy.KEEP, oneTimeWorkRequest)
                .enqueue();
    }
}
