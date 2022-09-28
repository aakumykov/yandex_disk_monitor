package com.github.aakumykov.yandex_disk_monitor.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.LiveData;

import com.github.aakumykov.yandex_disk_monitor.App;
import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.databinding.FragmentWithListBinding;
import com.github.aakumykov.yandex_disk_monitor.fragments.base.ListFragment;
import com.github.aakumykov.yandex_disk_monitor.future_data_module.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasTabText;

import java.util.List;

public class NewItemsFragment extends ListFragment implements HasTabText {

    private long mLastLaunchTime = 0L;
    private FragmentWithListBinding mViewBinding;

    public static Fragment create() {
        return new NewItemsFragment();
    }

    @StringRes
    public static int getTabTitle() {
        return R.string.NEW_ITEMS_FRAGMENT_tab_title;
    }

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        mLastLaunchTime = App.getLastLaunchTime(requireContext());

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
    public String getTabText() {
        return getString(R.string.NEW_ITEMS_FRAGMENT_tab_title);
    }
}
