package com.github.aakumykov.yandex_disk_monitor.activities;

import static androidx.work.PeriodicWorkRequest.MIN_PERIODIC_FLEX_MILLIS;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.core.app.NotificationChannelCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.preference.PreferenceManager;
import androidx.viewbinding.BuildConfig;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.Operation;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;
import androidx.work.WorkRequest;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.basics.BasicActivity;
import com.github.aakumykov.yandex_disk_monitor.config.NotificationsConfig;
import com.github.aakumykov.yandex_disk_monitor.databinding.ActivityStartBinding;
import com.github.aakumykov.yandex_disk_monitor.fragments.SettingsFragment;
import com.github.aakumykov.yandex_disk_monitor.fragments.TabbedFragment;
import com.github.aakumykov.yandex_disk_monitor.fragments.ViewFragment;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasCustomActions;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasCustomTitle;
import com.github.aakumykov.yandex_disk_monitor.interfaces.Navigator;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.other.CustomMenuAction;
import com.github.aakumykov.yandex_disk_monitor.other.SharedPreferencesProcessor2;
import com.github.aakumykov.yandex_disk_monitor.other.UpdatesCheckScheduler;
import com.github.aakumykov.yandex_disk_monitor.utils.MenuHelper;
import com.github.aakumykov.yandex_disk_monitor.view_model.interaction.InteractionViewModel;
import com.github.aakumykov.yandex_disk_monitor.workers.UpdatesCheckWorker;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

public class StartActivity extends BasicActivity implements Navigator, SharedPreferences.OnSharedPreferenceChangeListener {

    public static final String TAG = StartActivity.class.getSimpleName();
    public static final String ACTION_SHOW_NEW_ITEMS = "ACTION_SHOW_NEW_ITEMS";
    public static final String KEY_ACTION = "ACTION";
    private static final String WORK_ID_PREFS_NAME = "work_id";
    private static final String KEY_UPDATES_CHECK_WORK_ID = "updates_check_work_id";

    private ActivityStartBinding mViewBinding;
    private FragmentManager.FragmentLifecycleCallbacks mFragmentLifecycleCallbacks;
    @Nullable private Fragment mCurrentFragment;
    private FragmentManager mFragmentManager;
    private InteractionViewModel mInteractionViewModel;
    private SharedPreferencesProcessor2 mSharedPreferencesProcessor2;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        mViewBinding = ActivityStartBinding.inflate(getLayoutInflater());
        setContentView(mViewBinding.getRoot());
        setSupportActionBar(mViewBinding.toolbar);
        
        final UpdatesCheckScheduler updatesCheckScheduler = new UpdatesCheckScheduler(
                WorkManager.getInstance(this),
                createUpdatedCheckWorkRequest());

        mSharedPreferencesProcessor2 = new SharedPreferencesProcessor2((Context) this, updatesCheckScheduler);

        final ViewModelProvider viewModelProvider = new ViewModelProvider(this);

        mInteractionViewModel = viewModelProvider.get(InteractionViewModel.class);
        mInteractionViewModel.getItemClicks().observe(this, this::onItemClicked);

        mFragmentManager = getSupportFragmentManager();

        mFragmentLifecycleCallbacks = new FragmentManager.FragmentLifecycleCallbacks() {
            @Override
            public void onFragmentResumed(@NonNull FragmentManager fm, @NonNull Fragment f) {
                super.onFragmentResumed(fm, f);

                /* При выходе из фрагмента настроек mCurrentFragment
                будет фрагментом настроек, а f - другим (новым) фрагментом. */
                if (mCurrentFragment instanceof SettingsFragment)
                    processPreferences();

                /* Это присваивание должно происходить после того,
                как сравнили mCurrentFragment с SettingsFragment и
                обработали preferences. */
                mCurrentFragment = f;

                updatePageTitle(f);
                updateMenu();
                updateHomeButton();
            }
        };

        mFragmentManager.registerFragmentLifecycleCallbacks(mFragmentLifecycleCallbacks, false);


        if (null == savedInstanceState) {
            setFragment(TabbedFragment.create());
            processPreferences();
        }

        prepareNotificationChannel();

        processInputIntent(getIntent());
    }

    private WorkRequest createUpdatedCheckWorkRequest(long repeatIntervalMinutes) {

        return new PeriodicWorkRequest.Builder(
                UpdatesCheckWorker.class,
                (long) repeatIntervalMinutes,
                TimeUnit.MINUTES,
                MIN_PERIODIC_FLEX_MILLIS,
                TimeUnit.MILLISECONDS
        )
                .addTag(UpdatesCheckWorker.TAG)
                .build();
    }

    @Nullable
    private String restoreUpdatesCheckWorkerId() {
        return prefs().getString(KEY_UPDATES_CHECK_WORK_ID, null);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        processInputIntent(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        PreferenceManager.getDefaultSharedPreferences(this)
                .registerOnSharedPreferenceChangeListener(this);
    }

    @Override
    protected void onPause() {
        super.onPause();
        PreferenceManager.getDefaultSharedPreferences(this)
                .unregisterOnSharedPreferenceChangeListener(this);
    }

    @Override
    public void onSharedPreferenceChanged(SharedPreferences sharedPreferences, String key) {
//        SharedPreferencesProcessor.processChange(this, key, sharedPreferences);
        mSharedPreferencesProcessor2.processPreferencesChange(sharedPreferences, key);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        mFragmentManager.unregisterFragmentLifecycleCallbacks(mFragmentLifecycleCallbacks);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        updateMenu();
        return true;
    }

    @Override
    public boolean onSupportNavigateUp() {
//        return super.onSupportNavigateUp();
        mFragmentManager.popBackStack();
        return true;
    }


    private void updatePageTitle(Fragment f) {
        if (f instanceof HasCustomTitle)
            setTitle(((HasCustomTitle) f).getTitle());
    }

    private void updateMenu() {

        final Menu menu = mViewBinding.toolbar.getMenu();
        menu.clear();

        if (mCurrentFragment instanceof HasCustomActions) {

            final CustomMenuAction[] customActions = ((HasCustomActions) mCurrentFragment).getCustomActions();

            for (CustomMenuAction menuAction : customActions)
                MenuHelper.addMenuItem(this, menu, menuAction);
        }
    }

    private void updateHomeButton() {
        final ActionBar actionBar = getSupportActionBar();

        if (null == actionBar)
            return;

        actionBar.setDisplayHomeAsUpEnabled(mFragmentManager.getBackStackEntryCount() > 0);
    }


    @Override
    public void goBack() {
        mFragmentManager.popBackStack();
    }

    @Override
    public void goToPreferences() {
        mFragmentManager.beginTransaction()
                .addToBackStack(null)
                .setReorderingAllowed(true)
                .replace(R.id.fragmentContainerView, SettingsFragment.create(), null)
                .commit();
    }

    @Override
    public void goToNewItems() {
        showToast(R.string.not_implemented_yet);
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


    // Методы обработки настроек
    private void processPreferences() {

        SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(this);

        boolean updatesCheckEnabled = sharedPreferences.getBoolean("default_check_for_updates", true);

        final int defaultInterval = (BuildConfig.DEBUG) ?
                getResources().getInteger(R.integer.debug_updates_check_interval) :
                getResources().getInteger(R.integer.default_updates_check_interval);

        final String key = getString(R.string.PREF_KEY_updates_checking_interval);
        int updatesCheckInterval = sharedPreferences.getInt(key, defaultInterval);

        if (updatesCheckEnabled) {
            unScheduleUpdatesCheck();
            final UUID workId = scheduleUpdatesCheck(updatesCheckInterval);
            storeUpdatesCheckWorkId(workId);
        }
        else {
            unScheduleUpdatesCheck();
            clearUpdatesCheckWorkId();
        }
    }

    private UUID scheduleUpdatesCheck(int repeatIntervalMinutes) {

        // FIXME: repeatIntervalMinutes
        final PeriodicWorkRequest periodicWorkRequest = createUpdatedCheckWorkRequest((long) (10 * 60 * 1000));

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                UpdatesCheckWorker.UNIQUE_WORK_NAME,
                ExistingPeriodicWorkPolicy.REPLACE,
                periodicWorkRequest
                )
        .getState().observe(this, new Observer<Operation.State>() {
            @Override
            public void onChanged(Operation.State state) {
                if (state instanceof Operation.State.SUCCESS) {
//                    showToast(getString(R.string.updates_check_is_scheduled));
                }
                else if (state instanceof Operation.State.FAILURE)
                    showToast(getString(R.string.error_scheduling_updates_check));
            }
        });

        return periodicWorkRequest.getId();
    }

    private void unScheduleUpdatesCheck() {
        WorkManager.getInstance(this)
                .cancelUniqueWork(UpdatesCheckWorker.UNIQUE_WORK_NAME);
    }


    // Методы настройки каналов уведомлений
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

    private void showNewItems(Intent intentFromNotification) {
//        mInteractionViewModel.showNewItems();

        Bundle arguments = new Bundle();
        arguments.putString(KEY_ACTION, ACTION_SHOW_NEW_ITEMS);
        arguments.putStringArrayList(UpdatesCheckWorker.KEY_NEW_ITEMS_NAME_LIST,
                intentFromNotification.getStringArrayListExtra(UpdatesCheckWorker.KEY_NEW_ITEMS_NAME_LIST));

        TabbedFragment tabbedFragment = TabbedFragment.create();
        tabbedFragment.setArguments(arguments);

        setFragment(tabbedFragment);
    }


    private void processInputIntent(Intent intent) {

        if (ACTION_SHOW_NEW_ITEMS.equals(intent.getAction()))
            showNewItems(intent);
    }

    private void onItemClicked(@NonNull CloudItem cloudItem) {
        displayImage(cloudItem);
    }

    private void displayImage(CloudItem cloudItem) {

        Bundle arguments = new Bundle();
        arguments.putString(ViewFragment.IMAGE_FILE_PATH, cloudItem.getImageFilePath());
        arguments.putString(ViewFragment.IMAGE_NAME, cloudItem.name);

        ViewFragment fragment = ViewFragment.create();
        fragment.setArguments(arguments);

        loadFragment(fragment);
    }


    private void storeUpdatesCheckWorkId(UUID workId) {
        prefs().edit().putString(KEY_UPDATES_CHECK_WORK_ID, workId.toString()).apply();
    }

    private void clearUpdatesCheckWorkId() {
        prefs().edit().remove(KEY_UPDATES_CHECK_WORK_ID).apply();
    }

    private SharedPreferences prefs() {
        return getSharedPreferences(WORK_ID_PREFS_NAME, MODE_PRIVATE);
    }

}
