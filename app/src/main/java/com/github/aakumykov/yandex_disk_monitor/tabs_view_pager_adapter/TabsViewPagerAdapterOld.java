package com.github.aakumykov.yandex_disk_monitor.tabs_view_pager_adapter;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.Lifecycle;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.fragments.cc_fragments_in_tabs.old.AllItemsFragment;
import com.github.aakumykov.yandex_disk_monitor.fragments.cc_fragments_in_tabs.old.NewItemsFragment;

public class TabsViewPagerAdapterOld extends FragmentStateAdapter {

    private static final int TABS_COUNT = 2;

    public TabsViewPagerAdapterOld(@NonNull FragmentManager fragmentManager, @NonNull Lifecycle lifecycle) {
        super(fragmentManager, lifecycle);
    }

    @NonNull @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                return AllItemsFragment.create();
            case 1:
                return NewItemsFragment.create();
            default:
                throw new IllegalArgumentException("Неизвестная позиция фрагмента: "+position+" ");
        }
    }

    @Override
    public int getItemCount() {
        return TABS_COUNT;
    }

    public int getTabTitle(int position) {
        switch (position) {
            case 0:
                return R.string.TAB_all_items_title;
            case 1:
                return R.string.TAB_new_items_title;
            default:
                throw new IllegalArgumentException("Неизвестная позиция фрагмента: "+position+" ");
        }
    }
}
