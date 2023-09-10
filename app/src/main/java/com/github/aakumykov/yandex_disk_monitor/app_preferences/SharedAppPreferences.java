package com.github.aakumykov.yandex_disk_monitor.app_preferences;

import static com.github.aakumykov.argument_utils.ArgumentUtils.checkNotNull;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.text.TextUtils;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.preference.PreferenceManager;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.utils.AgeUtils;

public class SharedAppPreferences implements AppPreferences {

    private final Resources mResources;
    private final SharedPreferences mSharedPreferences;
    private MutableLiveData<String> mAuthTokenMutableLiveData;

    public SharedAppPreferences(Context context) {
        mResources = context.getResources();
        mSharedPreferences = PreferenceManager.getDefaultSharedPreferences(context);
        prepareLiveData();
    }


    private void prepareLiveData() {
        final String storedAuthToken = getYandexAuthToken();
        mAuthTokenMutableLiveData = new MutableLiveData<>(storedAuthToken);
    }


    @Override
    public boolean getUpdatesCheckEnabled() {
        return mSharedPreferences.getBoolean(string(R.string.PREF_KEY_check_for_updates), true);
    }

    @Override
    public long getUpdatesCheckInterval() {
        return mSharedPreferences.getInt(
                string(R.string.PREF_KEY_updates_checking_interval),
                mResources.getInteger(R.integer.default_updates_check_interval));
    }

    @Override
    public long getNewItemsMaxAge() {

        final String newItemsMaxAgeKey = string(R.string.PREF_KEY_new_items_max_age);
        final String defaultNewItemsMaxAge = string(R.string.default_new_items_max_age);

        final String maxAgePref = mSharedPreferences.getString(newItemsMaxAgeKey, defaultNewItemsMaxAge);

        return AgeUtils.age2long(maxAgePref);
    }

    @Nullable @Override
    public String getResourceKey() {
        final String debugResourceKey = mResources.getString(R.string.PREF_DEFAULT_resource_key);
        final String keyOfResourceKey = string(R.string.PREF_KEY_resource_key);
        return mSharedPreferences.getString(keyOfResourceKey, debugResourceKey);
    }

    @Override
    public void setResourceKey(@NonNull String resourceKey) {
        checkNotNull(resourceKey);
        final String keyOfResourceKey = string(R.string.PREF_KEY_resource_key);
        mSharedPreferences.edit().putString(keyOfResourceKey, resourceKey).apply();
    }

    @Override
    public boolean getPreparationIsDone() {
        return mSharedPreferences.getBoolean(
                string(R.string.PREF_KEY_preparation_is_done),
                false
        );
    }

    @Override
    public void setPreparationIsDone(boolean value) {
        mSharedPreferences.edit().putBoolean(
                string(R.string.PREF_KEY_preparation_is_done),
                value
        ).apply();
    }

    @Override
    public boolean getIsSortFromNewToOld() {
        return mSharedPreferences.getBoolean(
                string(R.string.PREF_KEY_sort_from_new_to_old),
                mResources.getBoolean(R.bool.default_sort_from_new_to_old)
        );
    }

    @Override
    public String getYandexAuthToken() {
        return mSharedPreferences.getString(
                string(R.string.PREF_KEY_yandex_auth_token),
                null);
    }

    @Override
    public void setYandexAuthToken(String authToken) {
        mSharedPreferences.edit().putString(string(R.string.PREF_KEY_yandex_auth_token), authToken).apply();
        updateAuthTokenLiveData(authToken);
    }

    @Override
    public void clearYandexAuthToken() {
        mSharedPreferences.edit().remove(string(R.string.PREF_KEY_yandex_auth_token)).apply();
        updateAuthTokenLiveData(null);
    }

    @Override
    public boolean hasYandexAuthToken() {
        final String authToken = mSharedPreferences.getString(
                string(R.string.PREF_KEY_yandex_auth_token),
                "")
                .trim();
        return !TextUtils.isEmpty(authToken);
    }

    @Override
    public LiveData<String> getAuthTokenLiveData() {
        return mAuthTokenMutableLiveData;
    }


    @Override
    public String getShareName() {
        return mSharedPreferences.getString(
                string(R.string.PREF_KEY_share_name), null);
    }

    @Override
    public void setShareName(String name) {
        mSharedPreferences.edit().putString(string(R.string.PREF_KEY_share_name), name).apply();
    }


    private String string(@StringRes int stringRes) {
        return mResources.getString(stringRes);
    }


    private void updateAuthTokenLiveData(@Nullable String value) {
        final String oldToken = mAuthTokenMutableLiveData.getValue();
        mAuthTokenMutableLiveData.postValue(value);
    }
}
