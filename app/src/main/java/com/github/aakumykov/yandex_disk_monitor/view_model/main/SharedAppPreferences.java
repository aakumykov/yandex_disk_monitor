package com.github.aakumykov.yandex_disk_monitor.view_model.main;

import android.content.SharedPreferences;
import android.content.res.Resources;

import androidx.annotation.StringRes;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.utils.AgeUtils;

public class SharedAppPreferences implements AppPreferences {

    private final Resources mResources;
    private final SharedPreferences mSharedPreferences;

    public SharedAppPreferences(Resources resources,  SharedPreferences sharedPreferences) {
        mResources = resources;
        mSharedPreferences = sharedPreferences;
    }


    @Override
    public boolean getUpdatesCheckEnabled() {
        return mSharedPreferences.getBoolean(getString(R.string.PREF_KEY_check_for_updates), true);
    }

    @Override
    public long getUpdatesCheckInterval() {
        return mSharedPreferences.getLong(
                getString(R.string.PREF_KEY_updates_checking_interval),
                mResources.getInteger(R.integer.default_updates_check_interval));
    }

    @Override
    public long getNewItemsMaxAge() {

        final long defaultMaxAge = AgeUtils.stringAge2long(
                mResources.getString(R.string.default_new_items_max_age));

        return mSharedPreferences.getLong(
                getString(R.string.PREF_KEY_new_items_max_age),
                );
    }


    private String getString(@StringRes int stringRes) {
        return mResources.getString(stringRes);
    }
}
