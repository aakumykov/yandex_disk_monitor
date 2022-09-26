package com.github.aakumykov.yandex_disk_monitor.fragments;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.LiveData;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.databinding.FragmentWithListBinding;
import com.github.aakumykov.yandex_disk_monitor.future_data_module.model.CloudItem;

import java.util.Date;
import java.util.List;

public class NewItemsFragment extends ListFragment {

    private static final String SHARED_PREFS_NAME = "new_items_fragment";
    private static final String KEY_LAST_LAUNCH_TIME = "LAST_LAUNCH_TIME";
    private long mLastLaunchTime = 0L;
    private FragmentWithListBinding mViewBinding;

    public static Fragment create() {
        return new NewItemsFragment();
    }

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        mLastLaunchTime = restoreOldLaunchTime();
//        saveNewLaunchTime();

        return super.onCreateView(inflater, container, savedInstanceState);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        mViewBinding = null;
    }

    @Override
    protected LiveData<List<CloudItem>> getListLiveData() {
        return viewModel().getNewItemsLiveData(mLastLaunchTime);
    }

    @Override
    public String getTitle() {
        return getString(R.string.NEW_ITEMS_FRAGMENT_page_title);
    }


    private long restoreOldLaunchTime() {
        return shredPrefs().getLong(KEY_LAST_LAUNCH_TIME, 0L);
    }

    private void saveNewLaunchTime() {
        shredPrefs().edit()
                .putLong(KEY_LAST_LAUNCH_TIME, new Date().getTime())
                .apply();
    }

    private SharedPreferences shredPrefs() {
        return requireContext().getSharedPreferences(SHARED_PREFS_NAME,
                Context.MODE_PRIVATE);
    }
}
