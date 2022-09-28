package com.github.aakumykov.yandex_disk_monitor;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.github.aakumykov.yandex_disk_monitor.fragments.AllItemsFragment;
import com.github.aakumykov.yandex_disk_monitor.fragments.NewItemsFragment;

public class TabsPagerAdapter extends FragmentStateAdapter {

    private static final int FRAMES_COUNT = 2;

    public TabsPagerAdapter(@NonNull Fragment fragment) {
        super(fragment);
    }

    @NonNull @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                return AllItemsFragment.create();
            case 1:
                return NewItemsFragment.create();
            default:
                throw new IllegalArgumentException("Фрагмент с номером "+position+" неизвестен.");
        }
    }

    @Override
    public int getItemCount() {
        return FRAMES_COUNT;
    }
}
