package com.github.aakumykov.yandex_disk_monitor;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.lifecycle.MutableLiveData;

public class SharedPreferencesPublisher {

    private final NewItemsMaxAgePreference mNewItemsMaxAgePreference;
    private final MutableLiveData<NewItemsMaxAgePreference> mNewItemsMaxAgeLiveData = new MutableLiveData<>();

    public SharedPreferencesPublisher(Context context) {
        mNewItemsMaxAgePreference = new NewItemsMaxAgePreference(context);
    }

    public void processChange(Context context, SharedPreferences sharedPreferences, String key) {
        if (mNewItemsMaxAgePreference.consumes(key))
            mNewItemsMaxAgeLiveData.postValue(mNewItemsMaxAgePreference.getNewValue(sharedPreferences));
    }
}
