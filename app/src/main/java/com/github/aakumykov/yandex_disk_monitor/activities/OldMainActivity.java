package com.github.aakumykov.yandex_disk_monitor.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.core.app.NotificationChannelCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.ViewModelProvider;
import androidx.preference.PreferenceManager;
import androidx.work.ListenableWorker;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import com.github.aakumykov.yandex_disk_monitor.App;
import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.app_preferences.AppPreferences;
import com.github.aakumykov.yandex_disk_monitor.audio_comment_recorder.recorder_view_model2.RecorderViewModel;
import com.github.aakumykov.yandex_disk_monitor.basics.BasicActivity;
import com.github.aakumykov.yandex_disk_monitor.config.NotificationsConfig;
import com.github.aakumykov.yandex_disk_monitor.databinding.ActivityMainOldBinding;
import com.github.aakumykov.yandex_disk_monitor.fragments.aa_first_run.FirstRunFragment;
import com.github.aakumykov.yandex_disk_monitor.fragments.bb_main_activity_tabs.TabbedFragmentOld;
import com.github.aakumykov.yandex_disk_monitor.fragments.dd_item_viewing_fragment.ItemViewingFragmentOld;
import com.github.aakumykov.yandex_disk_monitor.fragments.ss_settings.SettingsFragment;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasCustomActions;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasCustomTitle;
import com.github.aakumykov.yandex_disk_monitor.interfaces.Navigator;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.other.CustomMenuAction;
import com.github.aakumykov.yandex_disk_monitor.utils.DaggerViewModelsHelper;
import com.github.aakumykov.yandex_disk_monitor.utils.EnumUtils;
import com.github.aakumykov.yandex_disk_monitor.utils.MenuHelper;
import com.github.aakumykov.yandex_disk_monitor.utils.MenuUtils;
import com.github.aakumykov.yandex_disk_monitor.view_models.ViewModelsFactory;
import com.github.aakumykov.yandex_disk_monitor.view_models.interaction.ItemClicksViewModel;
import com.github.aakumykov.yandex_disk_monitor.view_models.navigation.NavigationDirection;
import com.github.aakumykov.yandex_disk_monitor.view_models.navigation.NavigationViewModel;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.SoundUploadingStarter;
import com.github.aakumykov.yandex_disk_monitor.workers.CheckForUpdatesSettingsWorker;
import com.github.aakumykov.yandex_disk_monitor.workers.UpdatesCheckWorker;
import com.gitlab.aakumykov.yandex_auth_helper.YandexAuthHelper;

public class OldMainActivity
        extends BasicActivity
        implements
            Navigator,
            SharedPreferences.OnSharedPreferenceChangeListener
{
    public static final String TAG = OldMainActivity.class.getSimpleName();
    public static final String ACTION_SHOW_NEW_ITEMS = "ACTION_SHOW_NEW_ITEMS";
    public static final String KEY_ACTION = "ACTION";

    private ActivityMainOldBinding mViewBinding;
    private FragmentManager.FragmentLifecycleCallbacks mFragmentLifecycleCallbacks;
    @Nullable private Fragment mCurrentFragment;
    private FragmentManager mFragmentManager;
    private ItemClicksViewModel mItemClicksViewModel;
    private AppPreferences mAppPreferences;
    private RecorderViewModel mRecorderViewModel;
    private NavigationViewModel mNavigationViewModel;
    private SoundUploadingStarter mSoundUploadingStarter;
    private YandexAuthHelper mYandexAuthHelper;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        mViewBinding = ActivityMainOldBinding.inflate(getLayoutInflater());
        setContentView(mViewBinding.getRoot());
        setSupportActionBar(mViewBinding.toolbar);

        prepareViewModels();

        mFragmentManager = getSupportFragmentManager();

        mFragmentLifecycleCallbacks = new FragmentManager.FragmentLifecycleCallbacks() {
            @Override
            public void onFragmentResumed(@NonNull FragmentManager fm, @NonNull Fragment f) {
                super.onFragmentResumed(fm, f);

                mCurrentFragment = f;

                updatePageTitle(f);
                updateMenu();
                updateHomeButton();
            }
        };

        mFragmentManager.registerFragmentLifecycleCallbacks(mFragmentLifecycleCallbacks, false);

        mAppPreferences = App.getAppComponentStatic().getAppPreferences();

        mSoundUploadingStarter = new SoundUploadingStarter(WorkManager.getInstance(this));

        if (null == savedInstanceState) {
            if (!mAppPreferences.getPreparationIsDone())
                setFragment(FirstRunFragment.create());
            else
                setFragment(TabbedFragmentOld.create());
        }

        prepareYandexAuthHelper();
        prepareNotificationChannel();
        processInputIntent(getIntent());
    }

    private void prepareViewModels() {
        final ViewModelProvider viewModelProvider = new ViewModelProvider(this);

        mItemClicksViewModel = viewModelProvider.get(ItemClicksViewModel.class);
        mItemClicksViewModel.getItemClicks().observe(this, this::onItemClicked);

        final ViewModelsFactory viewModelsFactory = ((App) getApplication()).getAppComponent().getViewModelsFactory();
        mRecorderViewModel = new ViewModelProvider(this, viewModelsFactory).get(RecorderViewModel.class);
        mRecorderViewModel.getRecorderIsActiveLiveData().observe(this, this::onRecorderIsActiveChanged);

        mNavigationViewModel = DaggerViewModelsHelper.get(this, NavigationViewModel.class);
        mNavigationViewModel.getNavigationEvents().observe(this, this::onNewNavigationEvent);
    }

    private void onNewNavigationEvent(NavigationDirection navigationDirection) {
        switch (navigationDirection) {
            case MAIN_SCREEN:
                setFragment(TabbedFragmentOld.create());
                break;

            case EXIT:
                finishAndRemoveTask();
                break;

            default:
                EnumUtils.throwUnknownValue(navigationDirection);
        }
    }

    private void onRecorderIsActiveChanged(Boolean isActive) {
        MenuUtils.setAllItemsEnabled(mViewBinding.toolbar.getMenu(), !isActive);
    }


    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        mYandexAuthHelper.processAuthResult(requestCode, resultCode, data);
        super.onActivityResult(requestCode, resultCode, data);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        processInputIntent(intent);
    }

    @Override
    protected void onStart() {
        super.onStart();
        PreferenceManager.getDefaultSharedPreferences(this).registerOnSharedPreferenceChangeListener(this);
    }

    @Override
    protected void onStop() {
        super.onStop();
        PreferenceManager.getDefaultSharedPreferences(this).unregisterOnSharedPreferenceChangeListener(this);
    }

    // FIXME: этот метод рушит приложение, если забыть добавить обработку новой настрйки...
    @Override
    public void onSharedPreferenceChanged(SharedPreferences sharedPreferences, String key) {

        final String checkForUpdatesKey = getString(R.string.PREF_KEY_check_for_updates);
        final String updatesCheckIntervalKey = getString(R.string.PREF_KEY_updates_checking_interval);
        final String newItemsMaxAgeKey = getString(R.string.PREF_KEY_new_items_max_age);
        final String preparationIdDoneKey = getString(R.string.PREF_KEY_preparation_is_done);
        final String yandexAuthTokenKey = getString(R.string.PREF_KEY_yandex_auth_token);

        if (checkForUpdatesKey.equals(key)) {
            processCheckForUpdatesPreference();
        }
        else if (updatesCheckIntervalKey.equals(key)) {
            processCheckForUpdatesPreference();
        }
        else if (newItemsMaxAgeKey.equals(key)) {
            // TODO: Обрабатывается другим механизмом (разобраться, каким).
//            showToast("Не реализовано");
//            processNewItemsMaxAgePreference(key, sharedPreferences);
        }
        else if (preparationIdDoneKey.equals(key)) {

        }
        else if (yandexAuthTokenKey.equals(key)) {
            updateMenu();
            /*if (mAppPreferences.hasYandexAuthToken())
                showToast("Вы авторизованы в Яндекс");
            else
                showToast("Вы разавторизованы в Яндекс");*/
        }
        else {
            Log.w(TAG, "Неизвестный параметр настроек '" + key + "'");
        }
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
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {

        final int itemId = item.getItemId();

        if (R.id.actionAppProperties == itemId) {
            openAppProperties();
            return true;
        }
        else
            return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onSupportNavigateUp() {
//        return super.onSupportNavigateUp();
        mFragmentManager.popBackStack();
        return true;
    }

    /*@Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        MainActivityPermissionsDispatcher.onRequestPermissionsResult(this, requestCode, grantResults);
    }*/

    private void updatePageTitle(Fragment f) {
        if (f instanceof HasCustomTitle)
            setTitle(((HasCustomTitle) f).getTitle());
    }

    private void updateMenu() {
        generateMenu();
        updateIndividualMenuItems();
    }

    private void generateMenu() {
        final Menu menu = mViewBinding.toolbar.getMenu();
        menu.clear();

        getMenuInflater().inflate(R.menu.app_properties, menu);

        if (mCurrentFragment instanceof HasCustomActions) {
            final CustomMenuAction[] customActions = ((HasCustomActions) mCurrentFragment).getCustomActions();
            MenuHelper.generateMenu(this, menu, customActions, false);
        }
    }

    private void updateIndividualMenuItems() {

        final Menu menu = mViewBinding.toolbar.getMenu();

        if (mAppPreferences.hasYandexAuthToken())
            MenuHelper.updateItem(menu,
                    R.id.actionAuthorization,
                    R.drawable.ic_logout,
                    R.string.MENU_ITEM_logout,
                    this::logout);
        else
            MenuHelper.updateItem(menu,
                    R.id.actionAuthorization,
                    R.drawable.ic_login,
                    R.string.MENU_ITEM_login,
                    this::  login);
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
    public void login() {
        mYandexAuthHelper.beginAuthorization();
    }

    @Override
    public void logout() {
        mAppPreferences.clearYandexAuthToken();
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

    @Override
    public void goToMainScreen(boolean clearBackStack) {
        if (clearBackStack)
            setFragment(TabbedFragmentOld.create());
        else
            loadFragment(TabbedFragmentOld.create());
    }

    @Override
    public void goToPreparation() {
        setFragment(FirstRunFragment.create());
    }

    @Override
    public void exitApp() {
        finishAndRemoveTask();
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
    private void processCheckForUpdatesPreference() {
        applyPreferenceChange(CheckForUpdatesSettingsWorker.class);
    }

    private void applyPreferenceChange(Class<? extends ListenableWorker> workerClass) {
        OneTimeWorkRequest oneTimeWorkRequest = new OneTimeWorkRequest.Builder(workerClass).build();
        WorkManager.getInstance(this).enqueue(oneTimeWorkRequest);
    }

    private void processUpdatesCheckIntervalPreference(String key, SharedPreferences sharedPreferences) {

    }

    private void processNewItemsMaxAgePreference(String key, SharedPreferences sharedPreferences) {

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
//        mItemClicksViewModel.showNewItems();

        Bundle arguments = new Bundle();
        arguments.putString(KEY_ACTION, ACTION_SHOW_NEW_ITEMS);
        arguments.putStringArrayList(UpdatesCheckWorker.KEY_NEW_ITEMS_NAME_LIST,
                intentFromNotification.getStringArrayListExtra(UpdatesCheckWorker.KEY_NEW_ITEMS_NAME_LIST));

        TabbedFragmentOld tabbedFragment = TabbedFragmentOld.create();
        tabbedFragment.setArguments(arguments);

        setFragment(tabbedFragment);
    }


    private void processInputIntent(Intent intent) {

        if (ACTION_SHOW_NEW_ITEMS.equals(intent.getAction()))
            showNewItems(intent);
    }

    private void onItemClicked(@NonNull CloudItem cloudItem) {
        if (cloudItem.isDir)
            showToast(R.string.not_implemented_yet);
        else
            displayImage(cloudItem);
    }

    private void displayImage(CloudItem cloudItem) {

        Bundle arguments = new Bundle();
        arguments.putString(ItemViewingFragmentOld.ITEM_ID, cloudItem.id);
//        arguments.putString(ItemViewingFragmentOld.IMAGE_FILE_PATH, cloudItem.getImageFilePath());
//        arguments.putString(ItemViewingFragmentOld.IMAGE_URL, cloudItem.getDownloadLink());

        ItemViewingFragmentOld fragment = ItemViewingFragmentOld.create();
        fragment.setArguments(arguments);

        loadFragment(fragment);
    }

    private void openAppProperties() {
        Intent intent = new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        intent.setData(Uri.parse("package:" + getPackageName()));
        startActivity(intent);
    }


    private void showAmplitudeView() {
        mViewBinding.levelView.setVisibility(View.VISIBLE);
    }

    private void hideAmplitudeView() {
        mViewBinding.levelView.setVisibility(View.GONE);
    }

    private void displayAmplitudeValue(double value) {
        mViewBinding.levelView.setProgress((int) value);
    }


    private void prepareYandexAuthHelper() {

        mYandexAuthHelper = new YandexAuthHelper(
                this,
                R.id.yandex_login_request_code,
                new YandexAuthHelper.Callbacks() {
                    @Override
                    public void onYandexAuthSuccess(@NonNull String authToken) {
                        mAppPreferences.setYandexAuthToken(authToken);
                    }

                    @Override
                    public void onYandexAuthFailed(@NonNull String errorMsg) {
                        showToast(getString(R.string.auth_error, errorMsg));
                    }
                }
        );
    }
}
