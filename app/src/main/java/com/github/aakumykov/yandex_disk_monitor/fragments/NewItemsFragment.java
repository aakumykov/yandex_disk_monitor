package com.github.aakumykov.yandex_disk_monitor.fragments;

import androidx.lifecycle.LiveData;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.future_data_module.model.CloudItem;

import java.util.List;

public class NewItemsFragment extends ListFragment {

    @Override
    protected LiveData<List<CloudItem>> getListLiveData() {
        return viewModel().getNewItemsLiveData();
    }

    @Override
    public String getTitle() {
        return getString(R.string.NEW_ITEMS_FRAGMENT_page_title);
    }
}
