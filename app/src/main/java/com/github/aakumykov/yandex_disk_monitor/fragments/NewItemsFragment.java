package com.github.aakumykov.yandex_disk_monitor.fragments;

import android.content.BroadcastReceiver;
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
import androidx.lifecycle.ViewModelProvider;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.view_model.main.ListViewModel;
import com.github.aakumykov.yandex_disk_monitor.view_model.main.ListViewModelFactoryHelper;

import java.util.List;

public class NewItemsFragment extends ListFragment {

    // FIXME: убрать
    private BroadcastReceiver mNewItemsBroadcastReceiver;
    private ListViewModel mViewModel;

    public static Fragment create() {
        return new NewItemsFragment();
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        mViewModel = new ViewModelProvider(requireActivity(), ListViewModelFactoryHelper.create(requireContext()))
                .get(ListViewModel.class);

        return super.onCreateView(inflater, container, savedInstanceState);
    }

    @Override
    public void onResume() {
        super.onResume();
    }

    @Override
    public void onPause() {
        super.onPause();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }

    @Override
    protected LiveData<List<CloudItem>> getListLiveData() {
        SharedPreferences sharedPreferences = requireContext().getSharedPreferences();
        return viewModel().getNewItemsLiveDataForApp()
    }


    @Override
    protected void onListChanged(List<CloudItem> cloudItemList) {
        super.onListChanged(cloudItemList);
        mViewModel.saveNewItemsSeeingTime();
    }


    @Override
    public String getTitle() {
        return getString(R.string.NEW_ITEMS_FRAGMENT_page_title);
    }
}
