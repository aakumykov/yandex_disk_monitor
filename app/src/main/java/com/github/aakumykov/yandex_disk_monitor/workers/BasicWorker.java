package com.github.aakumykov.yandex_disk_monitor.workers;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.work.Data;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.github.aakumykov.yandex_disk_monitor.config.WorkerDataConfig;

public abstract class BasicWorker extends Worker {

    public BasicWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @Nullable
    protected String getItemId() {
        final Data inputData = getInputData();
        return inputData.getString(WorkerDataConfig.ITEM_ID);
    }

    protected Data stringData(@NonNull final String key, String s) {
        return new Data.Builder()
                .putString(key, s)
                .build();
    }
}
