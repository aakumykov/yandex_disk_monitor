package com.github.aakumykov.yandex_disk_monitor.app_preferences;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.lifecycle.DefaultLifecycleObserver;
import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.preference.PreferenceManager;

import com.frybits.rx.preferences.livedata.LiveDataSharedPreferences;
import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.activities.UpdatesCheckPreference;
import com.github.aakumykov.yandex_disk_monitor.config.UpdatesCheckConfig;
import com.github.aakumykov.yandex_disk_monitor.utils.NewItemsMaxAgeUtils;

public class ObservableAppPreferences implements AppPreferences, DefaultLifecycleObserver {

    private final MutableLiveData<UpdatesCheckPreference> mUpdatesCheckPreferenceMutableLiveData = new MutableLiveData<>();
    private Context mContext;

    // TODO: builder
    private final UpdatesCheckPreference mCurrentUpdatesCheckPreference = new UpdatesCheckPreference();

    private LiveData<Boolean> mUpdatesCheckEnabledLiveData;
    private LiveData<Integer> mUpdatesCheckIntervalLiveData;
    private LiveData<String> mNewItemsMaxAgeLiveData;

    // TODO: DI
    public ObservableAppPreferences(Context context) {
        mContext = context;
    }


    @Override
    public void onCreate(@NonNull LifecycleOwner owner) {
        init();
    }

    @Override
    public void onDestroy(@NonNull LifecycleOwner owner) {
        release();
    }



    private void init() {

        LiveDataSharedPreferences liveDataSharedPreferences = LiveDataSharedPreferences.create(PreferenceManager.getDefaultSharedPreferences(mContext));

        mUpdatesCheckEnabledLiveData =
                liveDataSharedPreferences.getBoolean(string(R.string.PREF_KEY_check_for_updates), UpdatesCheckConfig.DEFAULT_UPDATES_CHECK_ENABLED).asLiveData();

        mUpdatesCheckIntervalLiveData =
                liveDataSharedPreferences.getInteger(string(R.string.PREF_KEY_updates_checking_interval), UpdatesCheckConfig.DEFAULT_UPDATES_CHECK_INTERVAL_MINUTES).asLiveData();

        mNewItemsMaxAgeLiveData =
                liveDataSharedPreferences.getString(string(R.string.PREF_KEY_new_items_max_age), string(UpdatesCheckConfig.DEFAULT_NEW_ITEMS_MAX_AGE)).asLiveData();


        MediatorLiveData<UpdatesCheckPreference> mediatorLiveData = new MediatorLiveData<>();

        mediatorLiveData.addSource(mUpdatesCheckEnabledLiveData, mCurrentUpdatesCheckPreference::setEnabled);
        mediatorLiveData.addSource(mUpdatesCheckIntervalLiveData, mCurrentUpdatesCheckPreference::setInterval);
        mediatorLiveData.addSource(mNewItemsMaxAgeLiveData, mCurrentUpdatesCheckPreference::setNewItemsMaxAge);

        // FIXME: этот метод не должен вызываться при единичном значении
        mUpdatesCheckPreferenceMutableLiveData.setValue(mCurrentUpdatesCheckPreference);
    }

    private void release() {
        mContext = null;
    }

    private String string(@StringRes int strRes) {
        return mContext.getString(strRes);
    }


    @Override
    public boolean getUpdatesCheckEnabled() {
        return Boolean.TRUE.equals(mUpdatesCheckEnabledLiveData.getValue());
    }

    @Override
    public long getUpdatesCheckInterval() {
        return mUpdatesCheckIntervalLiveData.getValue();
    }

    @Override
    public long getNewItemsMaxAge() {
        final String maxAgeString = mNewItemsMaxAgeLiveData.getValue();
        final String defaultMaxAgeString = string(UpdatesCheckConfig.DEFAULT_NEW_ITEMS_MAX_AGE);
        return (null != maxAgeString) ?
                NewItemsMaxAgeUtils.age2long(maxAgeString) :
                NewItemsMaxAgeUtils.age2long(defaultMaxAgeString);
    }

    @Nullable @Override
    public String getResourceKey() {
        return ;
    }

    @Override
    public boolean getPreparationIsDone() {
        return false;
    }

    @Override
    public void setPreparationIsDone(boolean value) {

    }

    @Override
    public boolean getIsSortFromNewToOld() {
        return false;
    }

    @Override
    public String getYandexAuthToken() {
        return null;
    }

    @Override
    public void setYandexAuthToken(String authToken) {

    }

    @Override
    public void clearYandexAuthToken() {

    }

    @Override
    public boolean hasYandexAuthToken() {
        return false;
    }

    @Override
    public LiveData<String> getAuthTokenLiveData() {
        return null;
    }

    @Override
    public String getShareName() {
        return null;
    }

    @Override
    public void setShareName(String name) {

    }
}
