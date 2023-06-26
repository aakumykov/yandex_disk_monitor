package com.github.aakumykov.yandex_disk_monitor.fragments.ss_settings;

import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.preference.EditTextPreference;
import androidx.preference.PreferenceCategory;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.PreferenceManager;
import androidx.preference.PreferenceScreen;
import androidx.preference.SwitchPreferenceCompat;

import com.frybits.rx.preferences.rx2.Rx2Preference;
import com.frybits.rx.preferences.rx2.Rx2SharedPreferences;
import com.github.aakumykov.yandex_disk_monitor.App;
import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.UpdateCheckConfig;
import com.github.aakumykov.yandex_disk_monitor.app_preferences.AppPreferences;
import com.github.aakumykov.yandex_disk_monitor.enums.OpState;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasCustomTitle;
import com.github.aakumykov.yandex_disk_monitor.workers.CheckForUpdatesSchedulingHelper;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;

import io.reactivex.Observer;
import io.reactivex.disposables.Disposable;

public class SettingsFragment extends PreferenceFragmentCompat implements HasCustomTitle {

    private static final String TAG = SettingsFragment.class.getSimpleName();
    private AppPreferences mAppPreferences;

    public static SettingsFragment create() {
        return new SettingsFragment();
    }

    @Override
    public void onCreatePreferences(@Nullable Bundle savedInstanceState, @Nullable String rootKey) {
        mAppPreferences = App.getAppComponentStatic().getAppPreferences();
        setPreferencesFromResource(R.xml.preferences, rootKey);
        addResourceKeyPreferenceItem();
    }

    @Override
    public void onStart() {
        super.onStart();

        /*App.getAppComponentStatic().getObservableAppPreferences().getUpdateCheckConfigLiveData().observe(this, new Observer<UpdateCheckConfig>() {
            @Override
            public void onChanged(UpdateCheckConfig updateCheckConfig) {
                onUpdateCheckConfigChanged(updateCheckConfig);
            }
        });*/

        Rx2SharedPreferences rx2SharedPreferences = Rx2SharedPreferences.create(PreferenceManager.getDefaultSharedPreferences(requireContext()));
        Rx2Preference<Boolean> booleanRx2Preference = rx2SharedPreferences.getBoolean(getString(R.string.PREF_KEY_check_for_updates));
        booleanRx2Preference.asObservable().subscribe(new Observer<Boolean>() {
            @Override
            public void onSubscribe(Disposable d) {
                Log.d(TAG, "onSubscribe() called with: d = [" + d + "]");
            }

            @Override
            public void onNext(Boolean aBoolean) {
                Log.d(TAG, "onNext() called with: aBoolean = [" + aBoolean + "]");
            }

            @Override
            public void onError(Throwable e) {
                Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
            }

            @Override
            public void onComplete() {
                Log.d(TAG, "onComplete() called");
            }
        });
    }

    private void onUpdateCheckConfigChanged(UpdateCheckConfig updateCheckConfig) {

        if (updateCheckConfig.isEnabled()) {
            CheckForUpdatesSchedulingHelper.enableUpdatesChecking(requireContext(), updateCheckConfig)
                    .observe(this, opState -> {
                        // FIXME: проверить
                        if (opState == OpState.ERROR) {
                            mAppPreferences.setUpdatesCheckEnabled(false);
                            revertCheckSwitch(false);
                            showToast(R.string.error_scheduling_updates_check);
                        }
                    });
        }
        else {
            CheckForUpdatesSchedulingHelper.disableUpdatesChecking(requireContext())
                    .observe(this, opState -> {
                        if (opState == OpState.ERROR) {
                            mAppPreferences.setUpdatesCheckEnabled(true);
                            revertCheckSwitch(false);
                            showToast(R.string.error_unscheduling_updates_check);
                        }
                    });
        }
    }

    private void revertCheckSwitch(boolean isEnabled) {
        SwitchPreferenceCompat switchPreferenceCompat = findPreference(getString(R.string.PREF_KEY_check_for_updates));
        if (null != switchPreferenceCompat)
            switchPreferenceCompat.setChecked(isEnabled);
    }

    private void showToast(@StringRes int strRes) {
        Toast.makeText(requireContext(), strRes, Toast.LENGTH_SHORT).show();
    }

    @Override
    public String getTitle() {
        return getString(R.string.SETTINGS_FRAGMENT_page_title);
    }


    private void addResourceKeyPreferenceItem() {

        PreferenceScreen preferenceScreen = findPreference(string(R.string.PREF_SCREEN_key));
        if (null == preferenceScreen) {
            Log.e(TAG, "PreferenceScreen не найден");
            return; }


        PreferenceCategory preferenceCategory = prefCategory(
                R.string.PREF_CAT_key_monitored_resource,
                R.string.PREF_CAT_title_monitored_share);

        preferenceScreen.addPreference(preferenceCategory);


        EditTextPreference editTextPreference = editTextPreference(
                R.string.PREF_KEY_resource_key,
                R.string.PREF_TITLE_resource_key,
                mAppPreferences.getResourceKey());

        preferenceCategory.addPreference(editTextPreference);
    }


    private PreferenceCategory prefCategory(@StringRes int categoryKeyResource, @StringRes int categoryTitleResource) {
        PreferenceCategory preferenceCategory = new PreferenceCategory(requireContext());
        preferenceCategory.setKey(string(categoryKeyResource));
        preferenceCategory.setTitle(categoryTitleResource);
        return preferenceCategory;
    }

    private <T> EditTextPreference editTextPreference(@StringRes int keyResource, @StringRes int titleResource, T defaultValue) {
        EditTextPreference editTextPreference = new EditTextPreference(requireContext());

        editTextPreference.setDialogTitle(titleResource);

        editTextPreference.setKey(string(keyResource));
        editTextPreference.setTitle(string(titleResource));
        editTextPreference.setDefaultValue(defaultValue);
        editTextPreference.setSummaryProvider(EditTextPreference.SimpleSummaryProvider.getInstance());

        return editTextPreference;
    }

    private String string(@StringRes int strRes) {
        return requireContext().getString(strRes);
    }

}
