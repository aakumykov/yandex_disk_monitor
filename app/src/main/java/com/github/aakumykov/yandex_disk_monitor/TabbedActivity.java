package com.github.aakumykov.yandex_disk_monitor;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.github.aakumykov.yandex_disk_monitor.basics.BasicActivity;
import com.github.aakumykov.yandex_disk_monitor.databinding.ActivityTabbedBinding;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class TabbedActivity extends BasicActivity {

    private ActivityTabbedBinding mViewBinding;
    private TabsPagerAdapter mPagerAdapter;


    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        mViewBinding = ActivityTabbedBinding.inflate(getLayoutInflater());
        setContentView(mViewBinding.getRoot());

        mPagerAdapter = new TabsPagerAdapter(this);

        mViewBinding.viewPager.setAdapter(mPagerAdapter);

        new TabLayoutMediator(
                mViewBinding.tabLayout,
                mViewBinding.viewPager,
                new TabLayoutMediator.TabConfigurationStrategy() {
                    @Override
                    public void onConfigureTab(@NonNull TabLayout.Tab tab, int position) {
                        tab.setText(mPagerAdapter.getTabTitle(position));
                    }
                }
        ).attach();

        mViewBinding.toolbar.setTitle(R.string.TABBED_ACTIVITY_page_title);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }
}
