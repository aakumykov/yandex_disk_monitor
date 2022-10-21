package com.github.aakumykov.yandex_disk_monitor.fragments;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.preference.PreferenceManager;
import androidx.work.OneTimeWorkRequest;
import androidx.work.Operation;
import androidx.work.WorkManager;

import com.github.aakumykov.yandex_disk_monitor.App;
import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.activities.StartActivity;
import com.github.aakumykov.yandex_disk_monitor.adapters.TabsPagerAdapter;
import com.github.aakumykov.yandex_disk_monitor.basics.BasicFragment;
import com.github.aakumykov.yandex_disk_monitor.databinding.FragmentTabbedBinding;
import com.github.aakumykov.yandex_disk_monitor.enums.SortingMode;
import com.github.aakumykov.yandex_disk_monitor.enums.TabMode;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasCustomActions;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasCustomTitle;
import com.github.aakumykov.yandex_disk_monitor.interfaces.Navigator;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.other.CustomMenuAction;
import com.github.aakumykov.yandex_disk_monitor.utils.AgeUtils;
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

import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.observers.DisposableObserver;

public class TabbedFragment extends BasicFragment implements HasCustomTitle, HasCustomActions {

    private static final int ALL_ITEMS_TAB_INDEX = 0;
    private static final int NEW_ITEMS_TAB_INDEX = 1;
    private static final String TAG = TabbedFragment.class.getSimpleName();
    private static final String KEY_SORTING_MODE = "sotring_mode";

    private FragmentTabbedBinding mViewBinding;
    private ListViewModel mViewModel;
    private InteractionViewModel mInteractionViewModel;
    private TabsPagerAdapter mPagerAdapter;
    private TabLayoutMediator mTabLayoutMediator;
    private int mTabNewItemsCount = 0;
    private final CompositeDisposable mCompositeDisposable = new CompositeDisposable();

    public static TabbedFragment create() {
        return new TabbedFragment();
    }

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        mViewModel = new ViewModelProvider(requireActivity(), ListViewModelFactoryHelper.create(requireContext()))
                .get(ListViewModel.class);

/*        mViewModel.getSortingModeLiveData().observe(getViewLifecycleOwner(), new Observer<SortingMode>() {
            @Override
            public void onChanged(SortingMode sortingMode) {
                Log.d(TAG, "режим сортировки: "+sortingMode);
            }
        });*/

        restoreSortingMode();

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

        mViewBinding.tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {

                // Если выбрана вкладка с "новые",
                // TabsFragment перестаёт наблюдать за новыми эл-ми.
                final int position = tab.getPosition();
                if (NEW_ITEMS_TAB_INDEX == position)
                    unsubscribeFromNewItems();
                else
                    subscribeToNewItems();

                updateNewItemsTabTitle();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
                Log.d(TAG, "");
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
                final int position = tab.getPosition();
                Log.d(TAG, "onTabReselected("+position+")");
            }
        });

        // При первом звпуске: если это не вкладка "новые", подписываюсь на новые элементы.
        if (NEW_ITEMS_TAB_INDEX != mViewBinding.tabLayout.getSelectedTabPosition())
            subscribeToNewItems();

        subscribeToNewItemsMaxAge();

        return mViewBinding.getRoot();
    }

    private void subscribeToNewItemsMaxAge() {
        mCompositeDisposable.add(
            ((App) requireActivity().getApplication()).rxSharedPreferences()
                    .getString(getString(R.string.PREF_KEY_new_items_max_age), getString(R.string.default_new_items_max_age))
                    .asObservable()
                    .subscribeWith(new DisposableObserver<String>() {
                        @Override
                        public void onNext(String s) {
                            final long newItemsMaxAge = AgeUtils.age2long(s);
                        }

                        @Override
                        public void onError(Throwable e) {

                        }

                        @Override
                        public void onComplete() {

                        }
                    })
            );
    }

    private void updateNewItemsTabTitle() {

        final TabLayout.Tab newItemsTab = mViewBinding.tabLayout.getTabAt(NEW_ITEMS_TAB_INDEX);
        final int selectedTabIndex = mViewBinding.tabLayout.getSelectedTabPosition();

        if (null == newItemsTab) {
            Log.w(TAG, "New Items tab is null");
            return;
        }

        // Если вкладка активна, её название "Новые"
        if (NEW_ITEMS_TAB_INDEX == selectedTabIndex || 0 == mTabNewItemsCount) {
            mTabNewItemsCount = 0;
            newItemsTab.setText(R.string.TAB_new_items_title);
        }
        // Если неактивна, отображаю число новых элементов, появившихся со времени её последнего открытия.
        else {
            final String title =
//                    string(R.string.TAB_new_items_title_with_number, mTabNewItemsCount);
                    getResources().getQuantityString(
                    R.plurals.tab_title_new_elements,
                    mTabNewItemsCount,
                    mTabNewItemsCount);

            newItemsTab.setText(title);
        }
    }

    @Override
    public void onResume() {
        super.onResume();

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
                        R.drawable.ic_sort,
                        R.string.MENU_ITEM_sorting,
                        true,
                        () -> {},
                        new CustomMenuAction[] {
                                new CustomMenuAction(
                                        R.drawable.ic_sort_by_name_direct,
                                        R.string.MENU_ITEM_sort_by_name_direct,
                                        false,
                                        () -> changeSortingMode(SortingMode.NAME_DIRECT)
                                ),
                                new CustomMenuAction(
                                        R.drawable.ic_sort_by_name_reverse,
                                        R.string.MENU_ITEM_sort_by_name_reverse,
                                        false,
                                        () -> changeSortingMode(SortingMode.NAME_REVERSE)
                                ),

                                new CustomMenuAction(
                                        R.drawable.ic_sort_by_time_reverse,
                                        R.string.MENU_ITEM_sort_by_time_reverse,
                                        false,
                                        () -> changeSortingMode(SortingMode.TIME_REVERSE)
                                ),
                                new CustomMenuAction(
                                        R.drawable.ic_sort_by_time_direct,
                                        R.string.MENU_ITEM_sort_by_time_direct,
                                        false,
                                        () -> changeSortingMode(SortingMode.TIME_DIRECT)
                                )
                        }
                ),
                new CustomMenuAction(
                        R.drawable.ic_worker,
                        R.string.MENU_ITEM_start_worker_manually,
                        true,
                        this::startWorkerManually
                )
                /*, new CustomMenuAction(
                        R.drawable.ic_load_list,
                        R.string.MENU_ITEM_load_list,
                        true,
                        () -> mViewModel.loadInitialList()
                )*/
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

    private void changeSortingMode(SortingMode sortingMode) {
        mViewModel.setSortingMode(sortingMode);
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
        mViewModel.getNewItemsLiveDataForTab().observe(getViewLifecycleOwner(), this::onNewTabItems);
    }

    private void unsubscribeFromNewItems() {
        mViewModel.getNewItemsLiveDataForTab().removeObserver(this::onNewTabItems);
    }

    private void onNewTabItems(List<CloudItem> cloudItemList) {
        mTabNewItemsCount = cloudItemList.size();
        updateNewItemsTabTitle();
    }

    private long currentTime() {
        return new Date().getTime();
    }

    private void storeSortingMode(SortingMode sortingMode) {
        PreferenceManager.getDefaultSharedPreferences(requireContext())
                .edit().putString(KEY_SORTING_MODE, sortingMode.name())
                .apply();
    }

    private void restoreSortingMode() {
        SortingMode sortingMode = SortingMode.valueOf(
                PreferenceManager.getDefaultSharedPreferences(requireContext())
                        .getString(KEY_SORTING_MODE, SortingMode.NAME_DIRECT.name())
        );
        mViewModel.setSortingMode(sortingMode);
    }
}
