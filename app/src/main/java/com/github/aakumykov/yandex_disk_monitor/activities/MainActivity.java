package com.github.aakumykov.yandex_disk_monitor.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;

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
import com.github.aakumykov.yandex_disk_monitor.app_preferences.SharedAppPreferences;
import com.github.aakumykov.yandex_disk_monitor.audio_comment_recorder.comment_recorder.CommentRecorder;
import com.github.aakumykov.yandex_disk_monitor.audio_comment_recorder.enums.RecorderAction;
import com.github.aakumykov.yandex_disk_monitor.audio_comment_recorder.view_model.RecorderViewModel;
import com.github.aakumykov.yandex_disk_monitor.basics.BasicActivity;
import com.github.aakumykov.yandex_disk_monitor.config.NotificationsConfig;
import com.github.aakumykov.yandex_disk_monitor.config.RecorderConfig;
import com.github.aakumykov.yandex_disk_monitor.databinding.ActivityStartBinding;
import com.github.aakumykov.yandex_disk_monitor.fragments.PreparationFragment;
import com.github.aakumykov.yandex_disk_monitor.fragments.SettingsFragment;
import com.github.aakumykov.yandex_disk_monitor.fragments.TabbedFragment;
import com.github.aakumykov.yandex_disk_monitor.fragments.ViewFragment;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasCustomActions;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasCustomTitle;
import com.github.aakumykov.yandex_disk_monitor.interfaces.Navigator;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.other.CustomMenuAction;
import com.github.aakumykov.yandex_disk_monitor.other.Event;
import com.github.aakumykov.yandex_disk_monitor.utils.EnumUtils;
import com.github.aakumykov.yandex_disk_monitor.utils.MenuHelper;
import com.github.aakumykov.yandex_disk_monitor.view_model.ViewModelsFactory;
import com.github.aakumykov.yandex_disk_monitor.view_model.interaction.InteractionViewModel;
import com.github.aakumykov.yandex_disk_monitor.workers.CheckForUpdatesSettingsWorker;
import com.github.aakumykov.yandex_disk_monitor.workers.UpdatesCheckWorker;

import java.io.File;

public class MainActivity extends BasicActivity
        implements Navigator, SharedPreferences.OnSharedPreferenceChangeListener
{
    public static final String TAG = MainActivity.class.getSimpleName();
    public static final String ACTION_SHOW_NEW_ITEMS = "ACTION_SHOW_NEW_ITEMS";
    public static final String KEY_ACTION = "ACTION";

    private ActivityStartBinding mViewBinding;
    private FragmentManager.FragmentLifecycleCallbacks mFragmentLifecycleCallbacks;
    @Nullable private Fragment mCurrentFragment;
    private FragmentManager mFragmentManager;
    private InteractionViewModel mInteractionViewModel;
    private AppPreferences mAppPreferences;
    private RecorderViewModel mRecorderViewModel;
    private CommentRecorder mCommentRecorder;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        mViewBinding = ActivityStartBinding.inflate(getLayoutInflater());
        setContentView(mViewBinding.getRoot());
        setSupportActionBar(mViewBinding.toolbar);

        final ViewModelProvider viewModelProvider = new ViewModelProvider(this);

        mInteractionViewModel = viewModelProvider.get(InteractionViewModel.class);
        mInteractionViewModel.getItemClicks().observe(this, this::onItemClicked);

        final ViewModelsFactory viewModelsFactory = ((App) getApplication()).getAppComponent().getViewModelsFactory();
        mRecorderViewModel = new ViewModelProvider(this, viewModelsFactory).get(RecorderViewModel.class);

        mRecorderViewModel.getRecorderControlLiveData().observe(this, this::onRecorderActionEvent);

        prepareCommentRecorder();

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

        mAppPreferences = new SharedAppPreferences(this);

        if (null == savedInstanceState) {
            if (!mAppPreferences.getPreparationIsDone())
                setFragment(PreparationFragment.create());
            else
                setFragment(TabbedFragment.create());
        }

        prepareNotificationChannel();
        processInputIntent(getIntent());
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

    // FIXME: этот метод рушит приложение, если забыть добавить обработку новой настрйки...
    @Override
    public void onSharedPreferenceChanged(SharedPreferences sharedPreferences, String key) {

        final String checkForUpdatesKey = getString(R.string.PREF_KEY_check_for_updates);
        final String updatesCheckIntervalKey = getString(R.string.PREF_KEY_updates_checking_interval);
        final String newItemsMaxAgeKey = getString(R.string.PREF_KEY_new_items_max_age);
        final String preparationIdDoneKey = getString(R.string.PREF_KEY_preparation_is_done);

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
        else {
            Log.e(TAG, "Неизвестный параметр настроек '" + key + "'");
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


    private void prepareCommentRecorder() {
        mCommentRecorder = new CommentRecorder(new File(getCacheDir(), RecorderConfig.CACHE_DIR_NAME));
    }

    private void onRecorderActionEvent(Event<RecorderAction> recorderActionEvent) {
        RecorderAction recorderAction = recorderActionEvent.getIfNotConsumed();

        if (null == recorderAction) {
            Log.e(TAG, "onRecorderActionEvent: событие уже потреблено");
            return;
        }

        switch (recorderAction.getCommand()) {
            case START:
                lockScreenOrientation();
                mCommentRecorder.startRecordingFor((((RecorderAction.RecorderActionStart) recorderAction).getItem()));
                break;
            case STOP:
                mCommentRecorder.finishRecording();
                unlockScreenOrientation();
                break;
            default:
                EnumUtils.throwUnknownValue(recorderAction);
        }
    }

    private void lockScreenOrientation() {
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LOCKED);
    }

    private void unlockScreenOrientation() {
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_SENSOR);
    }


    private void updatePageTitle(Fragment f) {
        if (f instanceof HasCustomTitle)
            setTitle(((HasCustomTitle) f).getTitle());
    }

    private void updateMenu() {

        final Menu menu = mViewBinding.toolbar.getMenu();
        menu.clear();

        getMenuInflater().inflate(R.menu.app_properties, menu);

        if (mCurrentFragment instanceof HasCustomActions) {
            final CustomMenuAction[] customActions = ((HasCustomActions) mCurrentFragment).getCustomActions();
            MenuHelper.generateMenu(this, menu, customActions, false);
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

    @Override
    public void goToMainScreen(boolean clearBackStack) {
        if (clearBackStack)
            setFragment(TabbedFragment.create());
        else
            loadFragment(TabbedFragment.create());
    }

    @Override
    public void goToPreparation() {
        setFragment(PreparationFragment.create());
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
        if (cloudItem.isDir)
            showToast(R.string.not_implemented_yet);
        else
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

    private void openAppProperties() {
        Intent intent = new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        intent.setData(Uri.parse("package:" + getPackageName()));
        startActivity(intent);
    }
}
