package com.github.aakumykov.yandex_disk_monitor.fragments;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.work.OneTimeWorkRequest;
import androidx.work.Operation;
import androidx.work.WorkManager;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.TimeHolder;
import com.github.aakumykov.yandex_disk_monitor.activities.StartActivity;
import com.github.aakumykov.yandex_disk_monitor.adapters.TabsPagerAdapter;
import com.github.aakumykov.yandex_disk_monitor.basics.BasicFragment;
import com.github.aakumykov.yandex_disk_monitor.databinding.FragmentTabbedBinding;
import com.github.aakumykov.yandex_disk_monitor.enums.TabMode;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasCustomActions;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasCustomTitle;
import com.github.aakumykov.yandex_disk_monitor.interfaces.Navigator;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.other.CustomMenuAction;
import com.github.aakumykov.yandex_disk_monitor.utils.EnumUtils;
import com.github.aakumykov.yandex_disk_monitor.view_model.interaction.InteractionViewModel;
import com.github.aakumykov.yandex_disk_monitor.view_model.main.ListViewModel;
import com.github.aakumykov.yandex_disk_monitor.view_model.main.ListViewModelFactoryHelper;
import com.github.aakumykov.yandex_disk_monitor.workers.UpdatesCheckWorker;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class TabbedFragment extends BasicFragment implements HasCustomTitle, HasCustomActions {

    private static final int ALL_ITEMS_TAB_INDEX = 0;
    private static final int NEW_ITEMS_TAB_INDEX = 1;
    private static final String TAG = TabbedFragment.class.getSimpleName();

    private FragmentTabbedBinding mViewBinding;
    private ListViewModel mViewModel;
    private InteractionViewModel mInteractionViewModel;
    private TabsPagerAdapter mPagerAdapter;
    private TabLayoutMediator mTabLayoutMediator;
    private long mLastFragmentOpeningTime;
    private TimeHolder mLastTimeHolder;

    public static TabbedFragment create() {
        return new TabbedFragment();
    }

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        mViewModel = new ViewModelProvider(requireActivity(), ListViewModelFactoryHelper.create(requireContext()))
                .get(ListViewModel.class);

//        mInteractionViewModel = new ViewModelProvider(requireActivity()).get(InteractionViewModel.class);

//        mInteractionViewModel.getTabSwitch().observe(getViewLifecycleOwner(), this::onTabModeChanged);

        mViewBinding = FragmentTabbedBinding.inflate(getLayoutInflater());

        mPagerAdapter = new TabsPagerAdapter(
                getChildFragmentManager(),
                getViewLifecycleOwner().getLifecycle()
        );

        mViewBinding.viewPager.setAdapter(mPagerAdapter);

        mTabLayoutMediator = new TabLayoutMediator(
                mViewBinding.tabLayout,
                mViewBinding.viewPager,
                new TabLayoutMediator.TabConfigurationStrategy() {
                    @Override
                    public void onConfigureTab(@NonNull TabLayout.Tab tab, int position) {
                        tab.setText(mPagerAdapter.getTabTitle(position));
                    }
                }
        );

        mTabLayoutMediator.attach();

        mLastTimeHolder = TimeHolder.getInstance();
        mLastTimeHolder.storeCurrentTime();

        mViewBinding.tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                final int position = tab.getPosition();
                Log.d(TAG, "onTabSelected("+position+")");
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
                final int position = tab.getPosition();
                Log.d(TAG, "onTabUnselected("+position+")");
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
                final int position = tab.getPosition();
                Log.d(TAG, "onTabReselected("+position+")");
            }
        });

        return mViewBinding.getRoot();
    }

    @Override
    public void onResume() {
        super.onResume();

        mLastFragmentOpeningTime = currentTime();
        subscribeToNewItems();

        Bundle arguments = getArguments();

        if (null == arguments)
            return;

        final String action = arguments.getString(StartActivity.KEY_ACTION);

        if (StartActivity.ACTION_SHOW_NEW_ITEMS.equals(action)) {
            List<String> newItemsNameList = arguments.getStringArrayList(UpdatesCheckWorker.KEY_NEW_ITEMS_NAME_LIST);
            showNewItemsTab(newItemsNameList);
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        unsubscribeFromNewItems();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();

        mTabLayoutMediator.detach();
        mPagerAdapter = null;
        mViewBinding = null;
    }

    @Override
    public String getTitle() {
        return getString(R.string.TABBED_FRAGMENT_page_title);
    }

    @Override
    public CustomMenuAction[] getCustomActions() {
        return new CustomMenuAction[] {
                new CustomMenuAction(
                        R.drawable.ic_worker,
                        R.string.MENU_ITEM_start_worker_manually,
                        true,
                        this::startWorkerManually
                )
                , new CustomMenuAction(
                        R.drawable.ic_load_list,
                        R.string.MENU_ITEM_load_list,
                        true,
                        () -> mViewModel.loadInitialList()
                )
                , new CustomMenuAction(
                        R.drawable.ic_refresh,
                        R.string.MENU_ITEM_refresh,
                        true,
                        () -> mViewModel.refreshList()
                )
                , new CustomMenuAction(
                        R.drawable.ic_delete,
                        R.string.MENU_ITEM_clear_db,
                        true,
                        () -> mViewModel.clearDB()
                )
                , new CustomMenuAction(
                        R.drawable.ic_preferences,
                        R.string.MENU_ITEM_preferences,
                        false,
                        () -> ((Navigator) requireActivity()).goToPreferences()
                )
        };
    }

    private void startWorkerManually() {

        OneTimeWorkRequest oneTimeWorkRequest = new OneTimeWorkRequest.Builder(UpdatesCheckWorker.class)
                .setInitialDelay(3, TimeUnit.SECONDS)
                .addTag(UpdatesCheckWorker.TAG)
                .build();

        WorkManager.getInstance(requireContext()).enqueue(oneTimeWorkRequest)
                .getState().observe(getViewLifecycleOwner(), new Observer<Operation.State>() {
                    @Override
                    public void onChanged(Operation.State state) {
                        showToast((state instanceof Operation.State.SUCCESS) ? "Запланировано" : "Ошибка");
                    }
                });
    }


    private void onTabModeChanged(TabMode tabMode) {
        switch (tabMode) {
            case ALL_ITEMS:
                showAllItemsTab();
                break;
            case NEW_ITEMS:
                showNewItemsTab(null);
                break;
            default:
                EnumUtils.throwUnknownValue(tabMode);
        }
    }

    private void showAllItemsTab() {
        mViewBinding.viewPager.setCurrentItem(0);
    }

    private void showNewItemsTab(@Nullable List<String> newItemsNameList) {
        mViewBinding.viewPager.setCurrentItem(1);
    }


    private void subscribeToNewItems() {
        newItemsLiveData().observe(getViewLifecycleOwner(), this::onNewListItems);
    }

    private void unsubscribeFromNewItems() {
        newItemsLiveData().removeObserver(this::onNewListItems);
    }

    private LiveData<List<CloudItem>> newItemsLiveData() {
        return mViewModel.getNewItemsLiveData(mLastTimeHolder.getTime());
    }

    private void onNewListItems(List<CloudItem> cloudItemList) {

        final TabLayout.Tab tab = mViewBinding.tabLayout.getTabAt(NEW_ITEMS_TAB_INDEX);
        if (null == tab)
            return;

        final int count = cloudItemList.size();

        if (0 == count)
            tab.setText(R.string.TAB_new_items_title);
        else
            tab.setText(getResources().getQuantityString(R.plurals.tab_title_new_elements_title,count,count));
    }

    private long currentTime() {
        return new Date().getTime();
    }
}
