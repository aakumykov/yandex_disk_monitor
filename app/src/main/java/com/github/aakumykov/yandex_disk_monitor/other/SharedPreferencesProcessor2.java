package com.github.aakumykov.yandex_disk_monitor.other;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.github.aakumykov.yandex_disk_monitor.R;

public class SharedPreferencesProcessor2 {

    private static final String TAG = SharedPreferencesProcessor2.class.getSimpleName();

    private final Context mContext;
    private final UpdatesCheckScheduler mUpdatesCheckScheduler;


    public SharedPreferencesProcessor2(Context context,
                                       UpdatesCheckScheduler updatesCheckScheduler) {
        mContext = context;
        mUpdatesCheckScheduler = updatesCheckScheduler;
    }

    public void processPreferencesChange(SharedPreferences sharedPreferences, String key) {

        final String checkForUpdatesKey = mContext.getString(R.string.PREF_KEY_check_for_updates);
        final String updatesCheckInterval = mContext.getString(R.string.PREF_KEY_updates_checking_interval);
        final String newItemsMaxAgeKey = mContext.getString(R.string.PREF_KEY_new_items_max_age);


        if (checkForUpdatesKey.equals(key)) {
            processCheckForUpdatesPreference(key, sharedPreferences);
        }
        else if (updatesCheckInterval.equals(key)) {
            processUpdatesCheckIntervalPreference(key, sharedPreferences);
        }
        else if (newItemsMaxAgeKey.equals(key)) {
            processNewItemsMaxAgePreference(key, sharedPreferences);
        }
        else {
            Log.e(TAG, "Неизвестный параметр настроек '" + key + "'");
        }
    }


    private void processCheckForUpdatesPreference(String key, SharedPreferences sharedPreferences) {
        boolean isEnabled = sharedPreferences.getBoolean(key, true);
        if (isEnabled)
            mUpdatesCheckScheduler.enableChecks();
        else
            mUpdatesCheckScheduler.disableChecks();
    }

    private void processUpdatesCheckIntervalPreference(String key, SharedPreferences sharedPreferences) {

    }

    private void processNewItemsMaxAgePreference(String key, SharedPreferences sharedPreferences) {

    }
}
