package com.github.aakumykov.yandex_disk_monitor.utils;

import androidx.work.Data;

import com.github.aakumykov.yandex_disk_monitor.config.WorkerDataConfig;

public class WorkerDataHelper {

    public static Data error(final String errorMsg) {
        return string(WorkerDataConfig.ERROR_MSG, errorMsg);
    }

    public static Data string(final String key, final String value) {
        return new Data.Builder()
                .putString(key, value)
                .build();
    }
}
