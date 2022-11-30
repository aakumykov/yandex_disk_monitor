package com.github.aakumykov.yandex_disk_monitor.other;

import androidx.work.Constraints;
import androidx.work.NetworkType;

public class WorkerHelper {

    public static Constraints networkRequiredConstraint() {
        return new Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build();
    }
}
