package com.github.aakumykov.yandex_disk_monitor.worker_starters;

import androidx.work.WorkManager;

public abstract class WorkerStarter {

    protected final WorkManager mWorkManager;

    protected WorkerStarter(WorkManager workManager) {
        mWorkManager = workManager;
    }
}
