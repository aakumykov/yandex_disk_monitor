package com.github.aakumykov.yandex_disk_monitor;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.github.aakumykov.yandex_disk_monitor.fragments.AllItemsFragment;
import com.github.aakumykov.yandex_disk_monitor.fragments.NewItemsFragment;

public class TabsPagerAdapter extends FragmentStateAdapter {

    private static final int FRAMES_COUNT = 2;
    private Fragment mCurrentFragment;


    public TabsPagerAdapter(@NonNull Fragment fragment) {
        super(fragment);

        fragment.getChildFragmentManager().registerFragmentLifecycleCallbacks(new FragmentManager.FragmentLifecycleCallbacks() {
            @Override
            public void onFragmentResumed(@NonNull FragmentManager fm, @NonNull Fragment f) {
                super.onFragmentResumed(fm, f);
                mCurrentFragment = f;
            }
        }, false);
    }


    @NonNull @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                return AllItemsFragment.create();
            case 1:
                return NewItemsFragment.create();
            default:
                throwBadPositionException(position);
                return null;
        }
    }

    @Override
    public int getItemCount() {
        return FRAMES_COUNT;
    }

    @StringRes
    public int getTabTitle(int position) {
        switch (position) {
            case 0:
                return AllItemsFragment.getTabTitle();
            case 1:
                return NewItemsFragment.getTabTitle();
            default:
                throwBadPositionException(position);
                return 0;
        }
    }

    public Fragment getCurrentFragment() {
        return mCurrentFragment;
    }


    private void throwBadPositionException(int position) throws IllegalArgumentException {
        throw new IllegalArgumentException("Фрагмент с номером "+position+" неизвестен.");
    }
}
