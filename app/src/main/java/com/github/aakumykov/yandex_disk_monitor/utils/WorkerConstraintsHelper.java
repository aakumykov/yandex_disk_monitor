package com.github.aakumykov.yandex_disk_monitor.utils;

import androidx.work.Constraints;
import androidx.work.NetworkType;

public class WorkerConstraintsHelper {

    public static Constraints networkExists() {
        return new Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build();
    }
}
