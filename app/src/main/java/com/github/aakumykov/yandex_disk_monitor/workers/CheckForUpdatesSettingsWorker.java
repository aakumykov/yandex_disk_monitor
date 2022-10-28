package com.github.aakumykov.yandex_disk_monitor.workers;

import static androidx.work.PeriodicWorkRequest.MIN_PERIODIC_FLEX_MILLIS;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.preference.PreferenceManager;
import androidx.work.Constraints;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;
import androidx.work.WorkerParameters;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.app_preferences.AppPreferences;
import com.github.aakumykov.yandex_disk_monitor.app_preferences.SharedAppPreferences;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;

import java.util.concurrent.TimeUnit;

public class CheckForUpdatesSettingsWorker extends SettingsWorker {

    private static final String TAG = CheckForUpdatesSettingsWorker.class.getSimpleName();
    private final AppPreferences mAppPreferences;


    public CheckForUpdatesSettingsWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
        mAppPreferences = new SharedAppPreferences(context.getResources(), PreferenceManager.getDefaultSharedPreferences(context));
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
                        UpdatesCheckWorker.TAG,
                        ExistingPeriodicWorkPolicy.REPLACE,
                        periodicWorkRequest);
    }

    private void unScheduleUpdatesCheck() {
        WorkManager.getInstance(context())
                .cancelUniqueWork(UpdatesCheckWorker.TAG);
    }

    private PeriodicWorkRequest createUpdatedCheckWorkRequest() {

        final Constraints constraints = new Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .setRequiresBatteryNotLow(true)
                .build();

        return new PeriodicWorkRequest.Builder(
                UpdatesCheckWorker.class,
                mAppPreferences.getUpdatesCheckInterval(),
                TimeUnit.MINUTES,
                MIN_PERIODIC_FLEX_MILLIS,
                TimeUnit.MILLISECONDS
        )
                .setConstraints(constraints)
                .addTag(UpdatesCheckWorker.TAG)
                .build();
    }
}
