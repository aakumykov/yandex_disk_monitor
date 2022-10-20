package com.github.aakumykov.yandex_disk_monitor.settings_publisher;

import android.content.SharedPreferences;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

public class AgeSettingsProvider extends SettingsProvider<AgeSettingEntity> {

    private static final String KEY_MAX_AGE = "AGE";
    private final static long DEFAULT_MAX_AGE = -1L;
    
    private final MutableLiveData<AgeSettingEntity> mMutableLiveData = new MutableLiveData<>();

    @Override
    public LiveData<AgeSettingEntity> getLiveData() {
        return mMutableLiveData;
    }

    @Override
    public boolean isConsumes(String changedKey) {
        switch (changedKey) {
            case KEY_MAX_AGE:
                return true;
            default:
                return false;
        }
    }

    @Override
    public void update(SharedPreferences sharedPreferences, String changedKey) {
        final long newValue = sharedPreferences.getLong(KEY_MAX_AGE, DEFAULT_MAX_AGE);
        mMutableLiveData.postValue(new AgeSettingEntity(newValue));
    }
}
