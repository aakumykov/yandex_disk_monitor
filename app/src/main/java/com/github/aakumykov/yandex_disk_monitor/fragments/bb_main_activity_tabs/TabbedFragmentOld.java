package com.github.aakumykov.yandex_disk_monitor.fragments.bb_main_activity_tabs;

import android.os.Bundle;
import android.util.Log;
import android.view.DragEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.preference.PreferenceManager;
import androidx.viewpager2.widget.ViewPager2;
import androidx.work.OneTimeWorkRequest;
import androidx.work.Operation;
import androidx.work.WorkManager;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.activities.OldMainActivity;
import com.github.aakumykov.yandex_disk_monitor.audio_comment_recorder.recorder_view_model2.RecorderViewModel;
import com.github.aakumykov.yandex_disk_monitor.basics.BasicFragment;
import com.github.aakumykov.yandex_disk_monitor.config.ListSortingConfig;
import com.github.aakumykov.yandex_disk_monitor.databinding.FragmentTabbedBinding;
import com.github.aakumykov.yandex_disk_monitor.enums.ClientSortingMode;
import com.github.aakumykov.yandex_disk_monitor.enums.TabMode;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasCustomActions;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasCustomTitle;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.other.CustomMenuAction;
import com.github.aakumykov.yandex_disk_monitor.tabs_view_pager_adapter.TabsViewPagerAdapterOld;
import com.github.aakumykov.yandex_disk_monitor.utils.EnumUtils;
import com.github.aakumykov.yandex_disk_monitor.utils.TabLayoutUtils;
import com.github.aakumykov.yandex_disk_monitor.view_models.interaction.ItemInteractionViewModel;
import com.github.aakumykov.yandex_disk_monitor.view_models.interaction.PageInteractionViewModel;
import com.github.aakumykov.yandex_disk_monitor.view_models.list_view_model.ListViewModel;
import com.github.aakumykov.yandex_disk_monitor.workers.UpdatesCheckWorker;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class TabbedFragmentOld extends BasicFragment implements HasCustomTitle, HasCustomActions {

    private static final int NEW_ITEMS_TAB_INDEX = 1;
    private static final String TAG = TabbedFragmentOld.class.getSimpleName();

    private FragmentTabbedBinding mViewBinding;
    private ListViewModel mListViewModel;
    private RecorderViewModel mRecorderViewModel;
    private ItemInteractionViewModel mItemInteractionViewModel;
    private PageInteractionViewModel mPageInteractionViewModel;
    private TabsViewPagerAdapterOld mPagerAdapter;
    private TabLayoutMediator mTabLayoutMediator;
    private int mTabNewItemsCount = 0;
    private ViewPager2.OnPageChangeCallback mPageChangeCallback;

    public static TabbedFragmentOld create() {
        return new TabbedFragmentOld();
    }

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        final ViewModelProvider daggerViewModelProvider = new ViewModelProvider(requireActivity(), daggerViewModelsFactory());

        mListViewModel = daggerViewModelProvider.get(ListViewModel.class);
        mRecorderViewModel = daggerViewModelProvider.get(RecorderViewModel.class);
        mItemInteractionViewModel = daggerViewModelProvider.get(ItemInteractionViewModel.class);
        mPageInteractionViewModel = daggerViewModelProvider.get(PageInteractionViewModel.class);

        mRecorderViewModel.getRecorderIsActiveLiveData().observe(getViewLifecycleOwner(), this::onRecorderIsActiveChanged);

        restoreSortingMode();

        mViewBinding = FragmentTabbedBinding.inflate(getLayoutInflater());

        mPagerAdapter = new TabsViewPagerAdapterOld(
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

        mViewBinding.tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {

                if (isNewItemsTab(tab))
                    unsubscribeFromNewItems();
                else
                    subscribeToNewItems();

                updateNewItemsTabTitle();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
                if (isNewItemsTab(tab))
                    mListViewModel.setNewItemsTabLastVisitTime(currentTime());
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
                final int position = tab.getPosition();
            }
        });

        mViewBinding.viewPager.setOnDragListener(new View.OnDragListener() {
            @Override
            public boolean onDrag(View v, DragEvent event) {
                return false;
            }
        });

        mPageChangeCallback = new PageChangeCallback();

        mViewBinding.viewPager.registerOnPageChangeCallback(mPageChangeCallback);

        return mViewBinding.getRoot();
    }

    private void onRecorderIsActiveChanged(Boolean isRecorderActive) {
        mViewBinding.viewPager.setUserInputEnabled(!isRecorderActive);
        TabLayoutUtils.enableTabs(mViewBinding.tabLayout, !isRecorderActive);
    }

    private void updateNewItemsTabTitle() {

        final TabLayout.Tab newItemsTab = mViewBinding.tabLayout.getTabAt(NEW_ITEMS_TAB_INDEX);
        final int selectedTabIndex = mViewBinding.tabLayout.getSelectedTabPosition();

        if (null == newItemsTab) {
            Log.w(TAG, "New Items tab is null");
            return;
        }

        // Если вкладка активна, её название "Новые"
        if (NEW_ITEMS_TAB_INDEX == selectedTabIndex || 0 == mTabNewItemsCount)
            newItemsTab.setText(R.string.TAB_new_items_title);
        // Если неактивна, отображаю число новых элементов, появившихся со времени её последнего открытия.
        else
            newItemsTab.setText(getResources().getQuantityString(
                    R.plurals.tab_title_new_elements,
                    mTabNewItemsCount,
                    mTabNewItemsCount));
    }

    @Override
    public void onResume() {
        super.onResume();
        processArguments();
        subscribeToNewItems();
    }

    @Override
    public void onPause() {
        super.onPause();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();

        mViewBinding.viewPager.unregisterOnPageChangeCallback(mPageChangeCallback);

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
                        R.id.actionProbe,
                        R.drawable.ic_probe,
                        R.string.MENU_ITEM_probe,
                        true,
                        () -> onProbeMenuItemClicked()
                )
                , new CustomMenuAction(
                        R.id.actionSort,
                        R.drawable.ic_sort,
                        R.string.MENU_ITEM_sorting,
                        true,
                        () -> {},
                        new CustomMenuAction[] {
                                new CustomMenuAction(
                                        R.id.actionSortReverse,
                                        R.drawable.ic_sort_by_time_reverse,
                                        R.string.MENU_ITEM_sort_by_time_reverse,
                                        false,
                                        () -> changeSortingMode(ClientSortingMode.BY_FILE_CREATION_TIME_FROM_OLD_TO_NEW)
                                ),
                                new CustomMenuAction(
                                        R.id.actionSortDirect,
                                        R.drawable.ic_sort_by_time_direct,
                                        R.string.MENU_ITEM_sort_by_time_direct,
                                        false,
                                        () -> changeSortingMode(ClientSortingMode.BY_FILE_CREATION_TIME_FROM_NEW_TO_OLD)
                                )
                        }
                ),
                new CustomMenuAction(
                        R.id.actionManualCheckByWorker,
                        R.drawable.ic_worker,
                        R.string.MENU_ITEM_start_worker_manually,
                        true,
                        this::startWorkerManually
                )
                , new CustomMenuAction(
                        R.id.actionRefresh,
                        R.drawable.ic_refresh,
                        R.string.MENU_ITEM_refresh,
                        true,
                        () -> mListViewModel.refreshList()
                )
                , new CustomMenuAction(
                        R.id.actionDelete,
                        R.drawable.ic_delete,
                        R.string.MENU_ITEM_clear_db,
                        true,
                        () -> mListViewModel.clearDB()
                )
                , new CustomMenuAction(
                        R.id.actionPreferences,
                        R.drawable.ic_preferences,
                        R.string.MENU_ITEM_preferences,
                        false,
                        () -> showToast(R.string.not_implemented_yet)
                )
                , new CustomMenuAction(
                        R.id.actionAuthorization,
                        R.drawable.ic_login,
                        R.string.MENU_ITEM_login,
                        false,
                        () -> {}
                )
        };
    }

    private void onProbeMenuItemClicked() {
//        mListViewModel.probe()
        showToast("Нет проб");
    }


    private void processArguments() {
        Bundle arguments = getArguments();
        if (null != arguments) {
            final String action = arguments.getString(OldMainActivity.KEY_ACTION);
            if (OldMainActivity.ACTION_SHOW_NEW_ITEMS.equals(action)) {
                List<String> newItemsNameList = arguments.getStringArrayList(UpdatesCheckWorker.KEY_NEW_ITEMS_NAME_LIST);
                showNewItemsTab(newItemsNameList);
            }
        }
    }


    private void changeSortingMode(ClientSortingMode sortingMode) {
        mListViewModel.setSortingMode(sortingMode);
        storeSortingMode(sortingMode);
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
        mListViewModel.getNewItemsLiveDataForTab().observe(getViewLifecycleOwner(), this::onNewTabItems);
    }

    private void unsubscribeFromNewItems() {
        mListViewModel.getNewItemsLiveDataForTab().removeObserver(this::onNewTabItems);
    }

    private void onNewTabItems(List<CloudItem> cloudItemList) {
        mTabNewItemsCount = cloudItemList.size();
        updateNewItemsTabTitle();
    }

    private long currentTime() {
        return new Date().getTime();
    }

    private void storeSortingMode(ClientSortingMode sortingMode) {

        final boolean isDirect = ClientSortingMode.BY_FILE_CREATION_TIME_FROM_NEW_TO_OLD.equals(sortingMode);

        PreferenceManager.getDefaultSharedPreferences(requireContext()).edit()
                .putBoolean(getString(R.string.PREF_KEY_sort_from_new_to_old), isDirect)
                .apply();
    }

    private void restoreSortingMode() {

        final boolean defaultIsDirect = ClientSortingMode.BY_FILE_CREATION_TIME_FROM_NEW_TO_OLD.equals(ListSortingConfig.DEFAULT_SORTING_MODE);

        final boolean isDirect = PreferenceManager.getDefaultSharedPreferences(requireContext())
                .getBoolean(getString(R.string.PREF_KEY_sort_from_new_to_old), defaultIsDirect);

        final ClientSortingMode sortingMode = (isDirect) ? ClientSortingMode.BY_FILE_CREATION_TIME_FROM_NEW_TO_OLD : ClientSortingMode.BY_FILE_CREATION_TIME_FROM_OLD_TO_NEW;

        mListViewModel.setSortingMode(sortingMode);
    }

    private boolean isNewItemsTab(TabLayout.Tab tab) {
        return NEW_ITEMS_TAB_INDEX == tab.getPosition();
    }


    private class PageChangeCallback extends ViewPager2.OnPageChangeCallback {
        @Override
        public void onPageScrollStateChanged(int state) {
            final Boolean isScrolledNow = ViewPager2.SCROLL_STATE_IDLE != state;
            Log.d(TAG, "viewPager двигается: "+isScrolledNow);
            mPageInteractionViewModel.setPageIsInTransition(isScrolledNow);
            super.onPageScrollStateChanged(state);
        }
    }
}
