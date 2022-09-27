package com.github.aakumykov.yandex_disk_monitor;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.github.aakumykov.yandex_disk_monitor.fragments.AllItemsFragment;
import com.github.aakumykov.yandex_disk_monitor.fragments.NewItemsFragment;

public class MyPagerAdapter extends FragmentStateAdapter {

    private static final int FRAGMENTS_COUNT = 2;
    private final MutableLiveData<Fragment> mCurrentFragmentMutableLiveData = new MutableLiveData<>();

    public LiveData<Fragment> getCurrentFragmentLiveData() {
        return mCurrentFragmentMutableLiveData;
    }

    public MyPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);

        final FragmentManager fragmentManager = fragmentActivity.getSupportFragmentManager();

        fragmentManager.registerFragmentLifecycleCallbacks(new FragmentManager.FragmentLifecycleCallbacks() {
            @Override
            public void onFragmentResumed(@NonNull FragmentManager fm, @NonNull Fragment f) {
                super.onFragmentResumed(fm, f);
                mCurrentFragmentMutableLiveData.setValue(f);
            }
        }, false);
    }

    public MyPagerAdapter(@NonNull FragmentManager fragmentManager,
                          @NonNull Lifecycle lifecycle) {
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
                throw new IllegalArgumentException("Запрошен фрагмент с номером ("+position+"), превышающим их максимальное количество ("+FRAGMENTS_COUNT+")");
        }
    }

    @Override
    public int getItemCount() {
        return FRAGMENTS_COUNT;
    }

    @StringRes
    public int getTabTitle(int position) {
        return (0 == position) ? R.string.TAB_all_items : R.string.TAB_new_items;
    }
}
