package com.github.aakumykov.yandex_disk_monitor.download_managers;

import androidx.work.Constraints;
import androidx.work.ExistingWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import com.github.aakumykov.yandex_disk_monitor.workers.UpdatesCheckWorker2;

import java.util.UUID;

public class UpdatesCheckStarter {

    private static final String TAG = UpdatesCheckStarter.class.getSimpleName();
    private final WorkManager mWorkManager;

    public UpdatesCheckStarter(WorkManager workManager) {
        mWorkManager = workManager;
    }

    public UUID startUpdatesChecking() {

        final Constraints constraints = new Constraints.Builder()
//                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build();

        final OneTimeWorkRequest updatesCheckWorkRequest = new OneTimeWorkRequest.Builder(UpdatesCheckWorker2.class)
                .setConstraints(constraints)
                .build();

        mWorkManager.enqueueUniqueWork(
                TAG,
                ExistingWorkPolicy.KEEP,
                updatesCheckWorkRequest);

        return updatesCheckWorkRequest.getId();
    }
}
