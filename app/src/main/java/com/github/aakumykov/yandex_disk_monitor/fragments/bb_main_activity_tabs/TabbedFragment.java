package com.github.aakumykov.yandex_disk_monitor.fragments.bb_main_activity_tabs;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import androidx.work.Constraints;
import androidx.work.NetworkType;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import com.github.aakumykov.yandex_disk_monitor.App;
import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.RecordingEvent;
import com.github.aakumykov.yandex_disk_monitor.basics.BasicFragment;
import com.github.aakumykov.yandex_disk_monitor.config.NewItemsConstants;
import com.github.aakumykov.yandex_disk_monitor.databinding.FragmentTabbedBinding;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasCustomActions;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasCustomTitle;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasToolbar;
import com.github.aakumykov.yandex_disk_monitor.other.CustomMenuAction;
import com.github.aakumykov.yandex_disk_monitor.tabs_view_pager_adapter.TabsViewPagerAdapter;
import com.github.aakumykov.yandex_disk_monitor.utils.BundleHelper;
import com.github.aakumykov.yandex_disk_monitor.utils.DaggerViewModelsHelper;
import com.github.aakumykov.yandex_disk_monitor.utils.TabLayoutUtils;
import com.github.aakumykov.yandex_disk_monitor.utils.full_screen.FullScreenManager;
import com.github.aakumykov.yandex_disk_monitor.utils.full_screen.ScreenParams;
import com.github.aakumykov.yandex_disk_monitor.utils.full_screen.ViewMarginsAdjustmentHelper;
import com.github.aakumykov.yandex_disk_monitor.view_models.global_actions.GlobalAction;
import com.github.aakumykov.yandex_disk_monitor.view_models.global_actions.GlobalActionsViewModel;
import com.github.aakumykov.yandex_disk_monitor.view_models.navigation.NavigationDirection;
import com.github.aakumykov.yandex_disk_monitor.view_models.navigation.NavigationViewModel;
import com.github.aakumykov.yandex_disk_monitor.workers.UpdatesCheckWorkerNew;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

public class TabbedFragment extends BasicFragment
        implements HasCustomTitle, HasCustomActions, HasToolbar {

    private static final String TAG = TabbedFragment.class.getSimpleName();
    private FragmentTabbedBinding mBinding;
    private TabLayoutMediator mTabLayoutMediator;
    private TabsViewPagerAdapter mTabsViewPagerAdapter;
    private final EventBus mEventBus = App.getAppComponentStatic().getEventBus();
    private NavigationViewModel mNavigationViewModel;
    private GlobalActionsViewModel mGlobalActionsViewModel;
    @Nullable private String mNewItemsId;
    private FullScreenManager mFullScreenManager;


    public static Fragment create() {
        return new TabbedFragment();
    }


    public static TabbedFragment create(@NonNull String newItemsId) {
        TabbedFragment tabbedFragment = new TabbedFragment();
        tabbedFragment.setArguments(BundleHelper.create(
                NewItemsConstants.KEY_NEW_ITEMS_ID,
                newItemsId
        ));
        return tabbedFragment;
    }


    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        mBinding = FragmentTabbedBinding.inflate(inflater, container, false);

        mNavigationViewModel = DaggerViewModelsHelper.get(requireActivity(), NavigationViewModel.class);

        mGlobalActionsViewModel = DaggerViewModelsHelper.get(requireActivity(), GlobalActionsViewModel.class);

        mTabsViewPagerAdapter = new TabsViewPagerAdapter(getChildFragmentManager(), getLifecycle());

        final Bundle arguments = getArguments();
        if (null != arguments) {
            mNewItemsId = arguments.getString(NewItemsConstants.KEY_NEW_ITEMS_ID);
            mTabsViewPagerAdapter.setNewItemsId(mNewItemsId);
        }

        mBinding.loadMoreButton.setOnClickListener(v -> onLoadMoreClicked());

        mBinding.viewPager.setAdapter(mTabsViewPagerAdapter);

        if (null != mNewItemsId)
            mBinding.viewPager.setCurrentItem(1, false);

        mTabLayoutMediator = new TabLayoutMediator(mBinding.tabLayout, mBinding.viewPager, this::onConfigureTab);

        mFullScreenManager = FullScreenManager.getInstance(requireActivity());
        mFullScreenManager.getScreenParams().observe(getViewLifecycleOwner(), this::onScreenParamsChanged);

        return mBinding.getRoot();
    }

    private void onScreenParamsChanged(ScreenParams screenParams) {
        if (screenParams.activityFitsSystemWindows)
            ViewMarginsAdjustmentHelper.adjustBottomMarginTo(mBinding.loadMoreButton, 0);
        else
            ViewMarginsAdjustmentHelper.adjustBottomMarginToInsets(mBinding.loadMoreButton, screenParams.insets);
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
//        mTabsViewPagerAdapter = null;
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
    public Toolbar getToolbar() {
        return mBinding.toolbarInclude.toolbar;
    }

    @Override
    public CustomMenuAction[] getCustomActions() {
        return new CustomMenuAction[] {
                new CustomMenuAction(
                        R.id.actionClearDb,
                        R.drawable.ic_delete,
                        R.string.MENU_ITEM_clear_db,
                        true,
                        false,
                        () -> {
                            App.getAppComponentStatic().getCloudItemRepository()
                                    .deleteAllItems();
                        }
                ),
                new CustomMenuAction(
                        R.id.actionCheckForUpdates,
                        R.drawable.ic_airplane,
                        R.string.MENU_ITEM_check_for_updates,
                        true,
                        true,
                        () -> { checkForUpdatesWithWorker(); }
                ),
                new CustomMenuAction(
                        R.id.actionRefresh,
                        R.drawable.ic_refresh,
                        R.string.checking_for_new_items,
                        true,
                        () -> mGlobalActionsViewModel.sendGlobalAction(GlobalAction.REFRESH)
                ),
                new CustomMenuAction(
                        R.id.actionPreferences,
                        R.drawable.ic_preferences,
                        R.string.MENU_ITEM_preferences,
                        false,
                        () -> mNavigationViewModel.navigateTo(NavigationDirection.APP_SETTINGS)
                ),
                new CustomMenuAction(
                        R.id.actionAuthorization,
                        R.drawable.ic_login,
                        R.string.MENU_ITEM_login,
                        false,
                        () -> {}
                )
        };
    }

    private void checkForUpdatesWithWorker() {

        final Constraints constraints = new Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .setRequiresBatteryNotLow(true)
                .build();

        OneTimeWorkRequest oneTimeWorkRequest =
                new OneTimeWorkRequest.Builder(UpdatesCheckWorkerNew.class)
                        .addTag(UpdatesCheckWorkerNew.TAG)
                        .setConstraints(constraints)
                        .build();

        final WorkManager workManager = WorkManager.getInstance(requireContext());

        workManager.enqueue(oneTimeWorkRequest);
    }


    private void onConfigureTab(TabLayout.Tab tab, int position) {
        tab.setText(mTabsViewPagerAdapter.getTabTitle(position));
    }


    private void onLoadMoreClicked() {
        mGlobalActionsViewModel.sendGlobalAction(GlobalAction.LOAD_MORE);
    }


    private void disableTabsSwitching() {
        mBinding.viewPager.setUserInputEnabled(false);
        TabLayoutUtils.enableTabs(mBinding.tabLayout, false);
    }

    private void enableTabsSwitching() {
        mBinding.viewPager.setUserInputEnabled(true);
        TabLayoutUtils.enableTabs(mBinding.tabLayout, true);
    }
}
