package com.github.aakumykov.yandex_disk_monitor.fragments;

import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.preference.PreferenceFragmentCompat;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasCustomTitle;

public class SettingsFragment extends PreferenceFragmentCompat implements HasCustomTitle {

    public static SettingsFragment create() {
        return new SettingsFragment();
    }

    @Override
    public void onCreatePreferences(@Nullable Bundle savedInstanceState, @Nullable String rootKey) {
        setPreferencesFromResource(R.xml.preferences, rootKey);
    }

    @Override
    public String getTitle() {
        return getString(R.string.SETTINGS_FRAGMENT_page_title);
    }
}
