package com.github.aakumykov.yandex_disk_monitor.fragments;

import android.os.Bundle;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.preference.EditTextPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceCategory;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.PreferenceManager;
import androidx.preference.PreferenceScreen;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.app_preferences.AppPreferences;
import com.github.aakumykov.yandex_disk_monitor.app_preferences.SharedAppPreferences;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasCustomTitle;

import javax.security.auth.login.LoginException;

public class SettingsFragment extends PreferenceFragmentCompat implements HasCustomTitle {

    private static final String TAG = SettingsFragment.class.getSimpleName();
    private AppPreferences mAppPreferences;

    public static SettingsFragment create() {
        return new SettingsFragment();
    }

    @Override
    public void onCreatePreferences(@Nullable Bundle savedInstanceState, @Nullable String rootKey) {

        mAppPreferences = new SharedAppPreferences(requireContext().getResources(), PreferenceManager.getDefaultSharedPreferences(requireContext()));

        setPreferencesFromResource(R.xml.preferences, rootKey);
        addResourceKeyPreferenceItem();
    }

    @Override
    public String getTitle() {
        return getString(R.string.SETTINGS_FRAGMENT_page_title);
    }

    private void addResourceKeyPreferenceItem() {

        final String preferenceScreenKey = "preferenceScreen";
        PreferenceScreen preferenceScreen = findPreference(preferenceScreenKey);
        if (null == preferenceScreen) {
            Log.e(TAG, "PreferenceScreen с ключом '"+preferenceScreenKey+"' не найден");
            return;
        }

        preferenceScreen.addPreference(categoryMonitoredResource());

        /*
        <PreferenceCategory android:key="categoryCloudResource"
        android:title="@string/PREF_CAT_title_monitored_share">

    </PreferenceCategory>*/

        final String categoryKey = "categoryCloudResource";

        PreferenceCategory preferenceCategory = findPreference(categoryKey);
        if (null == preferenceCategory) {
            Log.e(TAG, "Категория '"+categoryKey+"' не найдена.");
            return;
        }

        EditTextPreference resourceKeyPreference = new EditTextPreference(requireContext());
        resourceKeyPreference.setTitle(R.string.PREF_TITLE_resource_key);
        resourceKeyPreference.setKey(string(R.string.PREF_KEY_resource_key));
        resourceKeyPreference.setSummaryProvider(EditTextPreference.SimpleSummaryProvider.getInstance());
        resourceKeyPreference.setText(mAppPreferences.getResourceKey());

        preferenceCategory.addPreference(resourceKeyPreference);
    }

    private PreferenceCategory categoryMonitoredResource() {
    }


    private String string(@StringRes int strRes) {
        return requireContext().getString(strRes);
    }
}
