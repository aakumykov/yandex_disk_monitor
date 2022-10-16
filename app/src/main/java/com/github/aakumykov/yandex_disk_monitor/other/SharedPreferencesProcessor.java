package com.github.aakumykov.yandex_disk_monitor.other;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.github.aakumykov.yandex_disk_monitor.R;

public class SharedPreferencesProcessor {

    private static final String TAG = SharedPreferencesProcessor.class.getSimpleName();


    public static void processChange(Context context, String key, SharedPreferences sharedPreferences) {

        final String checkForUpdatesKey = context.getString(R.string.PREF_KEY_check_for_updates);

        final String updatesCheckInterval = context.getString(R.string.PREF_KEY_updates_checking_interval);

        final String newItemsMaxAgeKey = context.getString(R.string.PREF_KEY_new_items_max_age);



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



    private static void processCheckForUpdatesPreference(String key, SharedPreferences sharedPreferences) {

    }

    private static void processUpdatesCheckIntervalPreference(String key, SharedPreferences sharedPreferences) {

    }

    private static void processNewItemsMaxAgePreference(String key, SharedPreferences sharedPreferences) {

    }

}
