package com.github.aakumykov.yandex_disk_monitor.adapters;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.Lifecycle;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.fragments.stubs.StubFragment1;
import com.github.aakumykov.yandex_disk_monitor.fragments.stubs.StubFragment2;

public class TabsPagerAdapter extends FragmentStateAdapter {

    private static final int TABS_COUNT = 2;

    public TabsPagerAdapter(@NonNull FragmentManager fragmentManager, @NonNull Lifecycle lifecycle) {
        super(fragmentManager, lifecycle);
    }

    @NonNull @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                return StubFragment1.create();
            case 1:
                return StubFragment2.create();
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
