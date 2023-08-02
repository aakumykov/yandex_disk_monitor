package com.github.aakumykov.yandex_disk_monitor.fragments.ss_settings;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;

import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.appcompat.widget.Toolbar;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.preference.EditTextPreference;
import androidx.preference.PreferenceCategory;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.PreferenceScreen;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.app_preferences.AppPreferences;
import com.github.aakumykov.yandex_disk_monitor.app_preferences.SharedAppPreferences;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasCustomTitle;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasToolbar;
import com.github.aakumykov.yandex_disk_monitor.utils.ToolbarCreationHelper;
import com.google.android.material.appbar.MaterialToolbar;

public class SettingsFragment extends PreferenceFragmentCompat
        implements
        HasCustomTitle
        , HasToolbar
{
    private static final String TAG = SettingsFragment.class.getSimpleName();
    private AppPreferences mAppPreferences;
    private Context mContext;

    public static SettingsFragment create() {
        return new SettingsFragment();
    }

    @Override
    public void onCreatePreferences(@Nullable Bundle savedInstanceState, @Nullable String rootKey) {

        mContext = requireContext();

        mAppPreferences = new SharedAppPreferences(mContext);

        setPreferencesFromResource(R.xml.preferences, rootKey);

        addResourceKeyPreferenceItem();
    }

    @Override
    public String getTitle() {
        return getString(R.string.SETTINGS_FRAGMENT_page_title);
    }

    @Override
    public Toolbar getToolbar() {
        return createAndAttachToolbar();
    }

    public static Toolbar generateToolbar(Context context, ViewGroup viewGroup) {
        View toolbarView = LayoutInflater.from(context).inflate(R.layout.toolbar, viewGroup, false);
        toolbarView.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return (MaterialToolbar) toolbarView;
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
        PreferenceCategory preferenceCategory = new PreferenceCategory(mContext);
        preferenceCategory.setKey(string(categoryKeyResource));
        preferenceCategory.setTitle(categoryTitleResource);
        return preferenceCategory;
    }

    private <T> EditTextPreference editTextPreference(@StringRes int keyResource, @StringRes int titleResource, T defaultValue) {
        EditTextPreference editTextPreference = new EditTextPreference(mContext);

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


    private Toolbar createAndAttachToolbar() {
        View rootView = getView();
        if (null == rootView)
            return null;

        ViewParent parentView = rootView.getParent();
        if (null == parentView)
            return null;

        ViewParent daddyView = parentView.getParent();
        if (!(daddyView instanceof ViewGroup)) {
            Log.w(TAG, "Second parent (daddy) of fragment rootView is not ViewGroup.");
            return null;
        }

        if (daddyView instanceof ConstraintLayout) {
            ConstraintLayout parent = (ConstraintLayout) daddyView;
            Toolbar toolbar = ToolbarCreationHelper.createToolbarForConstraintLayout(
                    R.layout.toolbar, parent, R.id.fragmentContainerView);
            parent.addView(toolbar, 0);
            return toolbar;
        }
        else {
            Log.w(TAG, "Toolbar attaching skipped: parent view found for attaching toolbar is not ConstraintLayout.");
            return null;
        }
    }
}
