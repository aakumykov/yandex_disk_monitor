package com.github.aakumykov.yandex_disk_monitor.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.github.aakumykov.yandex_disk_monitor.TabsPagerAdapter;
import com.github.aakumykov.yandex_disk_monitor.basics.BasicFragment;
import com.github.aakumykov.yandex_disk_monitor.databinding.FragmentTabbedBinding;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class TabbedFragment extends BasicFragment {

    private FragmentTabbedBinding mViewBinding;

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

        return mViewBinding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        mViewBinding = null;
    }
}
