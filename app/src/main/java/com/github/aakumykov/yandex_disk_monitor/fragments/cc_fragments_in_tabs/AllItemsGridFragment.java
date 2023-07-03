package com.github.aakumykov.yandex_disk_monitor.fragments.cc_fragments_in_tabs;

import androidx.lifecycle.LiveData;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

import java.util.List;

public class AllItemsGridFragment extends ItemsGridFragment{

    public static AllItemsGridFragment create() {
        return new AllItemsGridFragment();
    }

    @Override
    public String getTitle() {
        return getString(R.string.ALL_ITEMS_FRAGMENT_page_title);
    }

    @Override
    protected LiveData<List<CloudItem>> getItemsListLiveData() {
        return mItemsGridViewModel.getList();
    }
}
