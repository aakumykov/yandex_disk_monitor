package com.github.aakumykov.yandex_disk_monitor.tabs_view_pager_adapter;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.Lifecycle;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.fragments.cc_fragments_in_tabs.AllItemsGridFragment;
import com.github.aakumykov.yandex_disk_monitor.fragments.cc_fragments_in_tabs.ItemsGridFragment;
import com.github.aakumykov.yandex_disk_monitor.fragments.cc_fragments_in_tabs.NewItemsByTimeFragment;
import com.github.aakumykov.yandex_disk_monitor.fragments.cc_fragments_in_tabs.NewItemsWithIdFragment;

public class TabsViewPagerAdapter extends FragmentStateAdapter {

    @Nullable private String mNewItemsId;

    public TabsViewPagerAdapter(@NonNull FragmentManager fragmentManager, @NonNull Lifecycle lifecycle) {
        super(fragmentManager, lifecycle);
    }

    @NonNull @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                return AllItemsGridFragment.create();
            case 1:
                return newItemsFragment();
            default:
                throw new IllegalArgumentException("Некорректная позициия: " + position);
        }
    }

    @NonNull
    private ItemsGridFragment newItemsFragment() {
        if (null != mNewItemsId)
            return NewItemsWithIdFragment.create(mNewItemsId);
        else
            return NewItemsByTimeFragment.create();
    }

    @Override
    public int getItemCount() {
        return 2;
    }

    public int getTabTitle(int position) {
        switch (position) {
            case 0:
                return R.string.TAB_all_items_title;
            case 1:
                return R.string.TAB_new_items_title;
            default:
                throw new IllegalArgumentException("Некорректная позициия: " + position);
        }
    }

    public void setNewItemsId(String newItemsId) {
        mNewItemsId = newItemsId;
    }
}
