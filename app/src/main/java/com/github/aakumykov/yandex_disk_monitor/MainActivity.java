package com.github.aakumykov.yandex_disk_monitor;

import static androidx.work.PeriodicWorkRequest.MIN_PERIODIC_FLEX_MILLIS;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.core.app.NotificationChannelCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.res.ResourcesCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.Observer;
import androidx.preference.PreferenceManager;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.Operation;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import com.github.aakumykov.yandex_disk_monitor.basics.BasicActivity;
import com.github.aakumykov.yandex_disk_monitor.config.NotificationsConfig;
import com.github.aakumykov.yandex_disk_monitor.databinding.ActivityMainBinding;
import com.github.aakumykov.yandex_disk_monitor.fragments.NewItemsFragment;
import com.github.aakumykov.yandex_disk_monitor.fragments.SettingsFragment;
import com.github.aakumykov.yandex_disk_monitor.fragments.TabbedFragment;
import com.github.aakumykov.yandex_disk_monitor.fragments.ViewFragment;
import com.github.aakumykov.yandex_disk_monitor.future_data_module.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasCustomActions;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasCustomTitle;
import com.github.aakumykov.yandex_disk_monitor.interfaces.ImageDisplayer;
import com.github.aakumykov.yandex_disk_monitor.interfaces.MenuPublisher;
import com.github.aakumykov.yandex_disk_monitor.interfaces.Navigator;
import com.github.aakumykov.yandex_disk_monitor.interfaces.PageTitleManager;
import com.github.aakumykov.yandex_disk_monitor.interfaces.TitlePublisher;
import com.github.aakumykov.yandex_disk_monitor.other.CustomMenuAction;
import com.github.aakumykov.yandex_disk_monitor.utils.IconUtils;
import com.github.aakumykov.yandex_disk_monitor.workers.UpdateCheckWorker;

import java.util.concurrent.TimeUnit;

public class MainActivity extends BasicActivity
        implements PageTitleManager, ImageDisplayer, Navigator
{
    private static final String TAG = MainActivity.class.getSimpleName();
    private ActivityMainBinding mViewBinding;
    private FragmentManager mFragmentManager;
    private FragmentManager.FragmentLifecycleCallbacks mFragmentLifecycleCallback;
    private Fragment mCurrentFragment;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prepareLayout();
        prepareFragmentManager();

        if (null == savedInstanceState)
            setFragment(TabbedFragment.create());

        processPreferences();
        prepareNotificationChannel();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        mFragmentManager.unregisterFragmentLifecycleCallbacks(mFragmentLifecycleCallback);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        updateMenu();
        return true;
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }


    private void prepareLayout() {
        mViewBinding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(mViewBinding.getRoot());

        setSupportActionBar(mViewBinding.toolbar);
    }

    private void prepareFragmentManager() {
        mFragmentManager = getSupportFragmentManager();

        mFragmentLifecycleCallback = new FragmentManager.FragmentLifecycleCallbacks() {
            @Override
            public void onFragmentViewCreated(@NonNull FragmentManager fm, @NonNull Fragment f,
                                              @NonNull View v, @Nullable Bundle savedInstanceState) {
                super.onFragmentViewCreated(fm, f, v, savedInstanceState);

                mCurrentFragment = f;

                updateMenu();
                updateBackButton();
            }

            @Override
            public void onFragmentResumed(@NonNull FragmentManager fm, @NonNull Fragment f) {
                super.onFragmentResumed(fm, f);

                if (f instanceof HasCustomTitle)
                    setTitle(((HasCustomTitle) f).getTitle());
                else if (f instanceof TitlePublisher)
                    ((TitlePublisher) f).getTitleLiveData().observe(MainActivity.this, MainActivity.this::setTitle);

                if (f instanceof MenuPublisher)
                    ((MenuPublisher) f).getMenuLiveData().observe(MainActivity.this, MainActivity.this::updateCustomMenu);
                else
                    clearMenu();
            }

            @Override
            public void onFragmentPaused(@NonNull FragmentManager fm, @NonNull Fragment f) {
                super.onFragmentPaused(fm, f);

                if (f instanceof TitlePublisher)
                    ((TitlePublisher) f).getTitleLiveData().removeObservers(MainActivity.this);

                if (f instanceof MenuPublisher)
                    ((MenuPublisher) f).getMenuLiveData().removeObservers(MainActivity.this);
            }

            // TODO: заменить на onFragmentViewDestroyed
            @Override
            public void onFragmentDestroyed(@NonNull FragmentManager fm, @NonNull Fragment f) {
                super.onFragmentDestroyed(fm, f);

                if (f instanceof SettingsFragment)
                    processPreferences();
            }
        };

        mFragmentManager.registerFragmentLifecycleCallbacks(mFragmentLifecycleCallback, false);
    }

    private void updateCustomMenu(CustomMenuAction[] customMenuActions) {

        clearMenu();

        final Menu menu = mViewBinding.toolbar.getMenu();

        for (CustomMenuAction menuAction : customMenuActions) {

            Drawable icon = ResourcesCompat.getDrawable(getResources(), menuAction.iconRes, getTheme());
            if (null != icon)
                icon.setTint(Color.WHITE);

            MenuItem menuItem = menu.add(menuAction.titleRes);
            menuItem.setIcon(icon);
            menuItem.setOnMenuItemClickListener(item -> {
                menuAction.actionRunnable.run();
                return true;
            });
            menuItem.setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS);
        }
    }

    private void clearMenu() {
        mViewBinding.toolbar.getMenu().clear();
    }


    /**
     * Отображает фрагмент, очищая стопку фрагментов.
     * @param fragment
     */
    private void setFragment(@NonNull Fragment fragment) {

        mFragmentManager.clearBackStack(null);

        mFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainerView, fragment, null)
                .commit();
    }

    /**
     * Отображает фрагмент, добавляя его в стопку.
     * @param fragment
     */
    private void loadFragment(@NonNull Fragment fragment) {
        mFragmentManager.beginTransaction()
                .addToBackStack(null)
                .setReorderingAllowed(true)
                .replace(R.id.fragmentContainerView, fragment)
                .commit();
    }


    private void updateMenu() {

        /*Menu menu = mViewBinding.toolbar.getMenu();
        menu.clear();

        if (mCurrentFragment instanceof HasCustomActions)
            updateMenuActions((HasCustomActions) mCurrentFragment);

        addDefaultMenuItems(menu);*/
    }

    private void updateBackButton() {

        boolean upButtonEnabled = mFragmentManager.getBackStackEntryCount() > 0;

        ActionBar actionBar = getSupportActionBar();

        if (null != actionBar) {
            actionBar.setDisplayHomeAsUpEnabled(upButtonEnabled);
            actionBar.setDisplayShowHomeEnabled(upButtonEnabled);
        }
    }

    private void updateMenuActions(HasCustomActions customActions) {

        Menu menu = mViewBinding.toolbar.getMenu();

        for (CustomMenuAction customMenuAction : customActions.getCustomActions()) {

            Drawable icon = ResourcesCompat.getDrawable(getResources(), customMenuAction.iconRes, getTheme());
            if (null != icon)
                icon.setTint(Color.WHITE);

            MenuItem menuItem = menu.add(customMenuAction.titleRes);
            menuItem.setIcon(icon);
            menuItem.setOnMenuItemClickListener(item -> {
                customMenuAction.actionRunnable.run();
                return true;
            });
            menuItem.setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS);
        }
    }

    private void addDefaultMenuItems(Menu menu) {

        getMenuInflater().inflate(R.menu.default_menu, menu);

        MenuItem menuItem1 = menu.findItem(R.id.actionAppProperties).setOnMenuItemClickListener(item -> {
            openAndroidAppProperties();
            return true;
        });
        IconUtils.colorizeMenuIcon(menuItem1, Color.WHITE);


        MenuItem menuItem2 = menu.findItem(R.id.actionSettings).setOnMenuItemClickListener(item -> {
            goToPreferences();
            return true;
        });
        IconUtils.colorizeMenuIcon(menuItem2, Color.WHITE);


        final int menuId = View.generateViewId();
        menu.add(Menu.NONE, menuId, Menu.NONE, R.string.MENU_ITEM_new_items);
        final MenuItem newItemsMenuItem = menu.findItem(menuId);
        newItemsMenuItem.setIcon(R.drawable.ic_new_items);
        newItemsMenuItem.setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS);
        newItemsMenuItem.setOnMenuItemClickListener(item -> {
            goToNewItems();
            return true;
        });
        IconUtils.colorizeMenuIcon(newItemsMenuItem, Color.WHITE);
    }


    @Override
    public void setPageTitle(String title) {
        mViewBinding.toolbar.setTitle(title);
    }

    @Override
    public void goToDisplayImage(CloudItem cloudItem) {

        Bundle arguments = new Bundle();
        arguments.putString(ViewFragment.IMAGE_FILE_PATH, cloudItem.getImageFilePath());
        arguments.putString(ViewFragment.IMAGE_NAME, cloudItem.name);

        ViewFragment fragment = ViewFragment.create();
        fragment.setArguments(arguments);

        loadFragment(fragment);
    }

    @Override
    public void goBack() {
        mFragmentManager.popBackStack();
    }

    @Override
    public void goToPreferences() {
        loadFragment(SettingsFragment.create());
    }

    @Override
    public void goToNewItems() {
        loadFragment(NewItemsFragment.create());
    }


    private void openAndroidAppProperties() {
        Intent intent = new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        intent.setData(Uri.parse("package:" + getPackageName()));
        startActivity(intent);
    }

    private void processPreferences() {
        SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(this);

        boolean updatesCheckEnabled = sharedPreferences.getBoolean("check_for_updates", true);

        final int defaultInterval = (BuildConfig.DEBUG) ?
                getResources().getInteger(R.integer.debug_updates_check_interval) :
                getResources().getInteger(R.integer.default_updates_check_interval);

        final String key = getString(R.string.PREF_KEY_updates_checking_interval);
        int updatesCheckInterval = sharedPreferences.getInt(key, defaultInterval);

        if (updatesCheckEnabled) {
            unScheduleUpdatesCheck();
            scheduleUpdatesCheck(updatesCheckInterval);
        }
        else
            unScheduleUpdatesCheck();
    }

    private void scheduleUpdatesCheck(int repeatIntervalMinutes) {

        final PeriodicWorkRequest periodicWorkRequest = new PeriodicWorkRequest.Builder(
                UpdateCheckWorker.class,
                (long) repeatIntervalMinutes,
                TimeUnit.MINUTES,
                MIN_PERIODIC_FLEX_MILLIS,
                TimeUnit.MILLISECONDS
        )
                .build();

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                GlobalConstants.CHECK_UPDATES_WORK_NAME,
                ExistingPeriodicWorkPolicy.REPLACE,
                periodicWorkRequest
        ).getState().observe(this, new Observer<Operation.State>() {
            @Override
            public void onChanged(Operation.State state) {
                if (state instanceof Operation.State.SUCCESS)
                    showToast(getString(R.string.updates_check_is_scheduled));
                else if (state instanceof Operation.State.FAILURE)
                    showToast(getString(R.string.error_scheduling_updates_check));
            }
        });
    }

    private void unScheduleUpdatesCheck() {
        WorkManager.getInstance(this)
                .cancelUniqueWork(GlobalConstants.CHECK_UPDATES_WORK_NAME)
                /*.getState().observe(this, new Observer<Operation.State>() {
                    @Override
                    public void onChanged(Operation.State state) {
                        if (state instanceof Operation.State.SUCCESS)
                            showToast(getString(R.string.updates_check_is_unscheduled));
                        else if (state instanceof Operation.State.FAILURE)
                            showToast(getString(R.string.error_unscheduling_updates_check));
                    }
                })*/;
    }


    private void prepareNotificationChannel() {

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);

//        if (null != notificationManager.getNotificationChannel(NotificationsConfig.UPDATES_CHECK_CHANNEL_ID))
//        notificationManager.deleteNotificationChannel(NotificationsConfig.UPDATES_CHECK_CHANNEL_ID);

        notificationManager.createNotificationChannel(notificationChannel());
    }

    private NotificationChannelCompat notificationChannel() {

        return new NotificationChannelCompat.Builder(
                NotificationsConfig.UPDATES_CHECK_CHANNEL_ID,
                NotificationManagerCompat.IMPORTANCE_LOW
        )
                .setName(getString(R.string.NOTIFICATION_CHANNEL_updates_check_channel_name))
                .setDescription(getString(R.string.NOTIFICATION_CHANNEL_updates_check_channel_description))
                .build();
    }


}
