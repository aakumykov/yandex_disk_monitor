package com.github.aakumykov.yandex_disk_monitor.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.viewpager2.widget.ViewPager2;

import com.github.aakumykov.yandex_disk_monitor.TabsPagerAdapter;
import com.github.aakumykov.yandex_disk_monitor.basics.BasicFragment;
import com.github.aakumykov.yandex_disk_monitor.databinding.FragmentTabbedBinding;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasCustomActions;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasCustomTitle;
import com.github.aakumykov.yandex_disk_monitor.interfaces.MenuPublisher;
import com.github.aakumykov.yandex_disk_monitor.interfaces.TitlePublisher;
import com.github.aakumykov.yandex_disk_monitor.other.CustomMenuAction;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class TabbedFragment extends BasicFragment
        implements TitlePublisher, MenuPublisher
{
    private FragmentTabbedBinding mViewBinding;
    private ViewPager2.OnPageChangeCallback mOnPageChangeCallback;
    private final MutableLiveData<String> mPageTitleMutableLiveData = new MutableLiveData<>();
    private final MutableLiveData<CustomMenuAction[]> mMenuMutableLiveData = new MutableLiveData<>();

    public static TabbedFragment create() {
        return new TabbedFragment();
    }


    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        mViewBinding = FragmentTabbedBinding.inflate(inflater, container, false);

        final TabsPagerAdapter pagerAdapter = new TabsPagerAdapter(this);
        mViewBinding.viewPager2.setAdapter(pagerAdapter);

        new TabLayoutMediator(
                mViewBinding.tabLayout,
                mViewBinding.viewPager2,
                false,
                false,
                new TabLayoutMediator.TabConfigurationStrategy() {
                    @Override
                    public void onConfigureTab(@NonNull TabLayout.Tab tab, int position) {
                        tab.setText(pagerAdapter.getTabTitle(position));
                    }
                }
        ).attach();

        mOnPageChangeCallback = new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                publishPageTitle(pagerAdapter.getCurrentFragment());
                publishPageMenu(pagerAdapter.getCurrentFragment());
            }
        };

        mViewBinding.viewPager2.registerOnPageChangeCallback(mOnPageChangeCallback);

        return mViewBinding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        mViewBinding.viewPager2.unregisterOnPageChangeCallback(mOnPageChangeCallback);
        mViewBinding = null;
    }

    @Override
    public LiveData<String> getTitleLiveData() {
        return mPageTitleMutableLiveData;
    }


    private void publishPageTitle(Fragment fragment) {
        if (fragment instanceof HasCustomTitle)
            mPageTitleMutableLiveData.setValue(((HasCustomTitle) fragment).getTitle());
    }

    @Override
    public LiveData<CustomMenuAction[]> getMenuLiveData() {
        return mMenuMutableLiveData;
    }

    private void publishPageMenu(Fragment fragment) {
        if (fragment instanceof HasCustomActions)
            mMenuMutableLiveData.setValue(((HasCustomActions) fragment).getCustomActions());
    }
}
