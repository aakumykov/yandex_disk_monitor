package com.github.aakumykov.yandex_disk_monitor.fragments;

import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.preference.PreferenceFragmentCompat;

import com.github.aakumykov.yandex_disk_monitor.R;

public class SettingsFragment extends PreferenceFragmentCompat {

    public static SettingsFragment create() {
        return new SettingsFragment();
    }

    @Override
    public void onCreatePreferences(@Nullable Bundle savedInstanceState, @Nullable String rootKey) {
        setPreferencesFromResource(R.xml.preferences, rootKey);
    }
}
