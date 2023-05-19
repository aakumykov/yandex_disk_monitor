package com.github.aakumykov.yandex_disk_monitor.aa_new_tree.tabbed_fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.Lifecycle;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.github.aakumykov.yandex_disk_monitor.App;
import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.aa_new_tree.tabbed_fragment.list_fragment.ListFragment;
import com.github.aakumykov.yandex_disk_monitor.basics.BasicFragment;
import com.github.aakumykov.yandex_disk_monitor.databinding.FragmentTabbedBinding;
import com.github.aakumykov.yandex_disk_monitor.events.RecordingEvent;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasCustomActions;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasCustomTitle;
import com.github.aakumykov.yandex_disk_monitor.interfaces.Navigator;
import com.github.aakumykov.yandex_disk_monitor.other.CustomMenuAction;
import com.github.aakumykov.yandex_disk_monitor.utils.TabLayoutUtils;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

public class TabbedFragment extends BasicFragment implements HasCustomTitle, HasCustomActions {

    private FragmentTabbedBinding mBinding;
    private TabLayoutMediator mTabLayoutMediator;
    private ViewPagerAdapter mViewPagerAdapter;
    private final EventBus mEventBus = App.getAppComponentStatic().getEventBus();

    public static Fragment create() {
        return new TabbedFragment();
    }


    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        mBinding = FragmentTabbedBinding.inflate(inflater, container, false);

        mViewPagerAdapter = new ViewPagerAdapter(getChildFragmentManager(), getLifecycle());
        mBinding.viewPager.setAdapter(mViewPagerAdapter);

        mTabLayoutMediator = new TabLayoutMediator(mBinding.tabLayout, mBinding.viewPager, this::onConfigureTab);

        return mBinding.getRoot();
    }

    @Override
    public void onStart() {
        super.onStart();
        mTabLayoutMediator.attach();
        mEventBus.register(this);
    }

    @Override
    public void onStop() {
        super.onStop();
        mEventBus.unregister(this);
        mTabLayoutMediator.detach();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        mBinding.viewPager.setAdapter(null);
//        mViewPagerAdapter = null;
        mTabLayoutMediator = null;
        mBinding = null;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }


    @Subscribe(sticky = true)
    public void onRecordingStarted(RecordingEvent.Started started) {
        disableTabsSwitching();
    }

    @Subscribe(sticky = true)
    public void onRecordingStopped(RecordingEvent.Stopped stopped) {
        enableTabsSwitching();
    }


    @Override
    public String getTitle() {
        return getString(R.string.app_name);
    }


    @Override
    public CustomMenuAction[] getCustomActions() {
        return new CustomMenuAction[] {
                new CustomMenuAction(
                        R.id.actionPreferences,
                        R.drawable.ic_preferences,
                        R.string.MENU_ITEM_preferences,
                        false,
                        () -> ((Navigator) requireActivity()).goToPreferences()
                ),
                new CustomMenuAction(
                        R.id.actionAuthorization,
                        R.drawable.ic_login,
                        R.string.MENU_ITEM_login,
                        true,
                        () -> {}
                )
        };
    }


    private void onConfigureTab(TabLayout.Tab tab, int position) {
        tab.setText(mViewPagerAdapter.getTabTitle(position));
    }


    private void disableTabsSwitching() {
        mBinding.viewPager.setUserInputEnabled(false);
        TabLayoutUtils.enableTabs(mBinding.tabLayout, false);
    }

    private void enableTabsSwitching() {
        mBinding.viewPager.setUserInputEnabled(true);
        TabLayoutUtils.enableTabs(mBinding.tabLayout, true);
    }


    private static class ViewPagerAdapter extends FragmentStateAdapter {

        public ViewPagerAdapter(@NonNull FragmentManager fragmentManager, @NonNull Lifecycle lifecycle) {
            super(fragmentManager, lifecycle);
        }

        @NonNull @Override
        public Fragment createFragment(int position) {
            switch (position) {
                case 0:
                case 1:
                    return ListFragment.create();
                default:
                    throw new IllegalArgumentException("Некорректная позициия: "+position);
            }
        }

        @Override
        public int getItemCount() {
            return 2;
        }

        public int getTabTitle(int position) {
            switch (position) {
                case 0:
                case 1:
                    return R.string.TAB_all_items_title;
                default:
                    throw new IllegalArgumentException("Некорректная позициия: "+position);
            }
        }
    }
}
