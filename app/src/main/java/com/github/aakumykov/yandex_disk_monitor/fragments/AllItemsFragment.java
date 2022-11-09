package com.github.aakumykov.yandex_disk_monitor.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

import java.util.List;

public class AllItemsFragment extends ListFragment {


    private boolean mColdStart;

    public static AllItemsFragment create() {
        return new AllItemsFragment();
    }

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        mColdStart = (null == savedInstanceState);
        return super.onCreateView(inflater, container, savedInstanceState);
    }

    @Override
    public void onStart() {
        super.onStart();
//        if (mColdStart)
//            viewModel().startLoadAllItems();
    }

    @Override
    protected LiveData<List<CloudItem>> getListLiveData() {
        return viewModel().getAllItemsLiveData(
                viewModel().getAllItemsDisplayWindow()
        );
    }

    @Override
    protected void onLoadMoreClicked(View view) {
        viewModel().loadMoreOnAllItems();
    }

    @Override
    public String getTitle() {
        return requireContext().getString(R.string.ALL_ITEMS_FRAGMENT_page_title);
    }
}
