package com.github.aakumykov.yandex_disk_monitor.fragments.BB_fragments_in_tabs;

import android.view.View;

import androidx.lifecycle.LiveData;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.fragments.ListFragmentOld;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

import java.util.List;

public class AllItemsFragment extends ListFragmentOld {

    public static AllItemsFragment create() {
        return new AllItemsFragment();
    }

    @Override
    protected LiveData<List<CloudItem>> getListLiveData() {
        return viewModel().getAllItemsLiveData();
    }

    @Override
    protected void onLoadMoreClicked(View view) {
        viewModel().loadMoreOnAllItems(getLastItem());
    }

    @Override
    public String getTitle() {
        return requireContext().getString(R.string.ALL_ITEMS_FRAGMENT_page_title);
    }
}
