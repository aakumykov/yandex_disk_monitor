package com.github.aakumykov.yandex_disk_monitor.utils;

import static androidx.work.PeriodicWorkRequest.MIN_PERIODIC_FLEX_MILLIS;

import android.content.Context;

import androidx.arch.core.util.Function;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Transformations;
import androidx.work.Constraints;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.Operation;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import com.github.aakumykov.yandex_disk_monitor.UpdateCheckConfig;
import com.github.aakumykov.yandex_disk_monitor.enums.OpState;
import com.github.aakumykov.yandex_disk_monitor.workers.UpdatesCheckWorkerNew;
import com.github.aakumykov.yandex_disk_monitor.workers.UpdatesCheckWorkerOld;

import java.util.concurrent.TimeUnit;

public class CheckForUpdatesSchedulingHelper {

    public static LiveData<OpState> enableUpdatesChecking(Context context, UpdateCheckConfig updateCheckConfig) {

        final PeriodicWorkRequest periodicWorkRequest = createUpdatedCheckWorkRequest(updateCheckConfig);

        Operation operation = WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                UpdatesCheckWorkerOld.TAG,
                ExistingPeriodicWorkPolicy.REPLACE,
                periodicWorkRequest
        );

        return stateToOpState(operation.getState());
    }

    public static LiveData<OpState> disableUpdatesChecking(Context context) {
        return stateToOpState(
                WorkManager.getInstance(context).cancelUniqueWork(UpdatesCheckWorkerOld.TAG)
                        .getState()
        );
    }


    private static PeriodicWorkRequest createUpdatedCheckWorkRequest(UpdateCheckConfig updateCheckConfig) {

        final Constraints constraints = new Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .setRequiresBatteryNotLow(true)
                .build();

        return new PeriodicWorkRequest.Builder(
                UpdatesCheckWorkerNew.class,
                updateCheckConfig.getCheckInterval(),
                TimeUnit.MINUTES,
                MIN_PERIODIC_FLEX_MILLIS,
                TimeUnit.MILLISECONDS
        )
                .setConstraints(constraints)
                .addTag(UpdatesCheckWorkerOld.TAG)
                .build();
    }

    private static LiveData<OpState> stateToOpState(LiveData<Operation.State> state) {
        return Transformations.map(state, new Function<Operation.State, OpState>() {
            @Override
            public OpState apply(Operation.State state) {
                if (state instanceof Operation.State.SUCCESS)
                    return OpState.SUCCESS;
                else if (state instanceof Operation.State.IN_PROGRESS)
                    return OpState.BUSY;
                else if (state instanceof Operation.State.FAILURE)
                    return OpState.ERROR;
                else
                    return OpState.IDLE;
            }
        });
    }
}
