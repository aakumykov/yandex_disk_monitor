package com.github.aakumykov.yandex_disk_monitor.workers;

import static androidx.work.PeriodicWorkRequest.MIN_PERIODIC_FLEX_MILLIS;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;
import androidx.work.WorkerParameters;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;

import java.util.concurrent.TimeUnit;

public class CheckForUpdatesSettingsWorker extends SettingsWorker {

    private static final String TAG = CheckForUpdatesSettingsWorker.class.getSimpleName();

    public CheckForUpdatesSettingsWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }


    @NonNull @Override
    public Result doWork() {

        final boolean updateCheckEnabled = sharedPreferences().getBoolean(
                string(R.string.PREF_KEY_check_for_updates), true);

        try {
            unScheduleUpdatesCheck();

            if (updateCheckEnabled)
                scheduleUpdatesCheck();

            return Result.success();
        }
        catch (Exception e) {
            Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
            return Result.failure();
        }
    }


    private void scheduleUpdatesCheck() {

        final PeriodicWorkRequest periodicWorkRequest = createUpdatedCheckWorkRequest();

        WorkManager.getInstance(context()).enqueueUniquePeriodicWork(
                        UpdatesCheckWorker.UNIQUE_WORK_NAME,
                        ExistingPeriodicWorkPolicy.REPLACE,
                        periodicWorkRequest);
    }

    private void unScheduleUpdatesCheck() {
        WorkManager.getInstance(context())
                .cancelUniqueWork(UpdatesCheckWorker.UNIQUE_WORK_NAME);
    }

    private PeriodicWorkRequest createUpdatedCheckWorkRequest() {

        final int defaultInterval = integer(R.integer.default_updates_check_interval);

        final long updatesCheckInterval = sharedPreferences().getInt(
                string(R.string.PREF_KEY_updates_checking_interval),
                defaultInterval);

        return new PeriodicWorkRequest.Builder(
                UpdatesCheckWorker.class,
                updatesCheckInterval,
                TimeUnit.MINUTES,
                MIN_PERIODIC_FLEX_MILLIS,
                TimeUnit.MILLISECONDS
        )
                .addTag(UpdatesCheckWorker.TAG)
                .build();
    }
}
