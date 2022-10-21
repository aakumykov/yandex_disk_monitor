package com.github.aakumykov.yandex_disk_monitor;

import android.content.Context;
import android.content.SharedPreferences;

public class NewItemsMaxAgePreference {

    private final String mKey;
    private String mValue;
    private final String mDefaultValue;

    public NewItemsMaxAgePreference(Context context) {
        mKey = context.getString(R.string.PREF_KEY_new_items_max_age);
        mDefaultValue = context.getString(R.string.PREF_DEFAULT_VALUE_new_items_max_age);
    }

    public boolean consumes(String key) {
        return mKey.equals(key);
    }

    public NewItemsMaxAgePreference getNewValue(SharedPreferences sharedPreferences) {
        mValue = sharedPreferences.getString(mKey, mDefaultValue);
        return this;
    }
}
