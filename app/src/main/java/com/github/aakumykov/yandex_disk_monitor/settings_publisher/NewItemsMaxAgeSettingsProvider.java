package com.github.aakumykov.yandex_disk_monitor.settings_publisher;

import android.content.SharedPreferences;
import android.content.res.Resources;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.utils.AgeUtils;

public class NewItemsMaxAgeSettingsProvider extends SettingsProvider<NewItemsMaxAgeSettings> {

    public static final String TAG = NewItemsMaxAgeSettingsProvider.class.getSimpleName();
    private final String mKeyMaxAge;
    private final String mDefaultMaxAgeString;
    private final MutableLiveData<NewItemsMaxAgeSettings> mMutableLiveData = new MutableLiveData<>();


    public NewItemsMaxAgeSettingsProvider(@NonNull Resources resources) {
        super(resources);
        mKeyMaxAge = string(R.string.PREF_KEY_new_items_max_age);
        mDefaultMaxAgeString = string(R.string.DEFAULT_PREF_VALUE_new_items_max_age);
    }


    @Override
    public LiveData<NewItemsMaxAgeSettings> getLiveData() {
        return mMutableLiveData;
    }

    @Override
    public boolean isConsumes(@NonNull final String changedKey) {
        return mKeyMaxAge.equals(changedKey);
    }

    @Override
    public void update(SharedPreferences sharedPreferences, String changedKey) {
        final long newValue = AgeUtils.age2long(sharedPreferences.getString(mKeyMaxAge, mDefaultMaxAgeString));
        mMutableLiveData.postValue(new NewItemsMaxAgeSettings(newValue));
    }
}
