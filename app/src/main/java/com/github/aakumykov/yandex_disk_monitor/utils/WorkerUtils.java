package com.github.aakumykov.yandex_disk_monitor.utils;

import androidx.annotation.Nullable;
import androidx.work.Data;
import androidx.work.WorkInfo;

import com.github.aakumykov.yandex_disk_monitor.DataKeys;

public class WorkerUtils {

    @Nullable
    public static String getError(WorkInfo workInfo) {
        final Data data = workInfo.getOutputData();
        return data.getString(DataKeys.KEY_ERROR_MSG);
    }
}
