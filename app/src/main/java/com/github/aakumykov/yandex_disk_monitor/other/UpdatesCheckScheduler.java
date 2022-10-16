package com.github.aakumykov.yandex_disk_monitor.other;

import androidx.work.WorkManager;
import androidx.work.WorkRequest;

public class UpdatesCheckScheduler {

    private final WorkManager mWorkManager;

    public UpdatesCheckScheduler(WorkManager workManager, WorkRequest updatesCheckingWorkRequest) {
        mWorkManager = workManager;
    }

    public void enableChecks() {

    }

    public void disableChecks() {

    }
}
