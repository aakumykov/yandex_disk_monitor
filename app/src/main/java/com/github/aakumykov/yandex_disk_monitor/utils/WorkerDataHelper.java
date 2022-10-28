package com.github.aakumykov.yandex_disk_monitor.utils;

import androidx.work.Data;

import com.github.aakumykov.yandex_disk_monitor.constants.WorkerDataConstants;

public class WorkerDataHelper {

    public static Data error(final String errorMsg) {
        return string(WorkerDataConstants.ERROR_MSG, errorMsg);
    }

    public static Data string(final String key, final String value) {
        return new Data.Builder()
                .putString(key, value)
                .build();
    }
}
