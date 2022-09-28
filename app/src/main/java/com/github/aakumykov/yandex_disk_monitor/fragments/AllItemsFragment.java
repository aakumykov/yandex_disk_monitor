package com.github.aakumykov.yandex_disk_monitor.fragments;

import androidx.annotation.StringRes;
import androidx.lifecycle.LiveData;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.fragments.base.ListFragment;
import com.github.aakumykov.yandex_disk_monitor.future_data_module.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasTabText;

import java.util.List;

public class AllItemsFragment extends ListFragment implements HasTabText {


    public static AllItemsFragment create() {
        return new AllItemsFragment();
    }

    @StringRes
    public static int getTabTitle() {
        return R.string.ALL_ITEMS_FRAGMENT_tab_title;
    }

    @Override
    protected LiveData<List<CloudItem>> getListLiveData() {
        return viewModel().getAllItemsLiveData();
    }

    @Override
    public String getTabText() {
        return getString(R.string.ALL_ITEMS_FRAGMENT_tab_title);
    }
}
