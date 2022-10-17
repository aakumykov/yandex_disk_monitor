package com.github.aakumykov.yandex_disk_monitor.workers;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.IntegerRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.preference.PreferenceManager;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

public abstract class SettingsWorker extends Worker {

    private final Context mContext;
    @Nullable private volatile SharedPreferences mSharedPreferences;

    public SettingsWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
        mContext = context;
    }


    protected Context context() {
        return mContext;
    }

    protected synchronized SharedPreferences sharedPreferences() {
        if (null == mSharedPreferences)
            mSharedPreferences = PreferenceManager.getDefaultSharedPreferences(mContext);
        return mSharedPreferences;
    }

    protected String string(@StringRes int stringRes) {
        return mContext.getResources().getString(stringRes);
    }

    protected int integer(@IntegerRes int integerRes) {
        return mContext.getResources().getInteger(integerRes);
    }
}
