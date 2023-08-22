package com.github.aakumykov.yandex_disk_monitor.activities;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.github.aakumykov.panorama_fragment.start_screen.PanoramaViewerActivity;
import com.github.aakumykov.simple_audio_recorder.AudioRecorder;
import com.github.aakumykov.simple_audio_recorder.SimpleAudioRecorder;
import com.github.aakumykov.yandex_disk_monitor.App;
import com.github.aakumykov.yandex_disk_monitor.ItemAction;
import com.github.aakumykov.yandex_disk_monitor.ItemEventsDispatcher;
import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.RecorderViewController;
import com.github.aakumykov.yandex_disk_monitor.RecordingEvent;
import com.github.aakumykov.yandex_disk_monitor.SoundFileStateDAO;
import com.github.aakumykov.yandex_disk_monitor.SoundStateChanger;
import com.github.aakumykov.yandex_disk_monitor.TempFileCreator2;
import com.github.aakumykov.yandex_disk_monitor.TempFileNameGenerator;
import com.github.aakumykov.yandex_disk_monitor.UpdateCheckConfig;
import com.github.aakumykov.yandex_disk_monitor.app_preferences.AppPreferences;
import com.github.aakumykov.yandex_disk_monitor.app_preferences.ObservableAppPreferences;
import com.github.aakumykov.yandex_disk_monitor.basics.BasicActivity;
import com.github.aakumykov.yandex_disk_monitor.comment_recorder.CommentRecorder2;
import com.github.aakumykov.yandex_disk_monitor.config.DirsConfig;
import com.github.aakumykov.yandex_disk_monitor.config.NewItemsConstants;
import com.github.aakumykov.yandex_disk_monitor.config.TempFileConfig;
import com.github.aakumykov.yandex_disk_monitor.databinding.ActivityMainBinding;
import com.github.aakumykov.yandex_disk_monitor.file_data_source.SoundLocalDataSource2;
import com.github.aakumykov.yandex_disk_monitor.file_data_source.file_name_generator.FileNameGenerator;
import com.github.aakumykov.yandex_disk_monitor.fragments.bb_main_activity_tabs.TabbedFragment;
import com.github.aakumykov.yandex_disk_monitor.fragments.cc_fragments_in_tabs.NewItemsWithIdFragment;
import com.github.aakumykov.yandex_disk_monitor.fragments.dd_item_viewing_fragment.ItemViewingFragment;
import com.github.aakumykov.yandex_disk_monitor.fragments.ss_settings.SettingsFragment;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasCustomActions;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasCustomTitle;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasToolbar;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasToolbarColor;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.other.CustomMenuAction;
import com.github.aakumykov.yandex_disk_monitor.utils.CheckForUpdatesSchedulingHelper;
import com.github.aakumykov.yandex_disk_monitor.utils.DaggerViewModelsHelper;
import com.github.aakumykov.yandex_disk_monitor.utils.EnumUtils;
import com.github.aakumykov.yandex_disk_monitor.utils.MenuHelper;
import com.github.aakumykov.yandex_disk_monitor.utils.ScreenOrientationLocker;
import com.github.aakumykov.yandex_disk_monitor.utils.full_screen.FullScreenHelper2;
import com.github.aakumykov.yandex_disk_monitor.utils.full_screen.FullScreenToggler;
import com.github.aakumykov.yandex_disk_monitor.utils.full_screen.ToolbarShowHideHelper;
import com.github.aakumykov.yandex_disk_monitor.utils.full_screen.ViewMarginsAdjustmentHelper;
import com.github.aakumykov.yandex_disk_monitor.view_models.PageTitleViewModel;
import com.github.aakumykov.yandex_disk_monitor.view_models.navigation.NavigationDirection;
import com.github.aakumykov.yandex_disk_monitor.view_models.navigation.NavigationViewModel;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.SoundUploadingStarter;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;
import com.gitlab.aakumykov.yandex_auth_helper.YandexAuthHelper;
import com.google.android.material.color.MaterialColors;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import java.io.File;

import permissions.dispatcher.NeedsPermission;
import permissions.dispatcher.RuntimePermissions;

@RuntimePermissions
public class MainActivity extends BasicActivity
        implements
            FullScreenToggler.FullScreenToggleCallback,
            FullScreenHelper2.FullScreenHelperCallback
{
    private static final String TAG = MainActivity.class.getSimpleName();
    private ActivityMainBinding mBinding;

    private Toolbar mDefaultToolbar;
    @Nullable private Toolbar mCurrentToolbar;

    private FragmentManager mFragmentManager;
    private ScreenOrientationLocker mScreenOrientationLocker;
    private RecorderViewController mRecorderViewController;
    private final EventBus mEventBus = App.getAppComponentStatic().getEventBus();
    private CommentRecorder2 mCommentRecorder2;
    private PageTitleViewModel mPageTitleViewModel;
    private NavigationViewModel mNavigationViewModel;
    private FragmentManager.FragmentLifecycleCallbacks mFragmentLifecycleCallback;
    @Nullable private Fragment mCurrentFragment;

    private final AppPreferences mAppPreferences = App.getAppComponentStatic().getAppPreferences();
    private final ObservableAppPreferences mObservableAppPreferences = App.getAppComponentStatic().getObservableAppPreferences();

    private ItemEventsDispatcher mItemEventsDispatcher;
    private YandexAuthHelper mYandexAuthHelper;

    private boolean mPermissionDialogIsShown = false;

    private FullScreenHelper2 mFullScreenHelper2;
    private ToolbarShowHideHelper mToolbarShowHideHelper;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        first_prepareItemEventsDispatcher();
        second_prepareLayout();

        prepareToolbar();
        prepareViewModels();
        prepareFragments(savedInstanceState);
        prepareCommentRecorder();
        prepareYandexAuthHelper();
        prepareAppPreferences();

        prepareAndEnterFullScreen();

        mRecorderViewController = new RecorderViewController(mBinding.recorderView);
        mScreenOrientationLocker = new ScreenOrientationLocker(this);

        askForInitialPermissions();

        // FIXME: немного нелогичные название и функция
        processInputIntent(getIntent(), savedInstanceState);
    }

    private void prepareAndEnterFullScreen() {
        mFullScreenHelper2 = new FullScreenHelper2(this);
        mFullScreenHelper2.setCallback(this);
        mFullScreenHelper2.fitActivityToDeviceScreen(false);

        mToolbarShowHideHelper = new ToolbarShowHideHelper(mCurrentToolbar);
    }

    private void prepareToolbar() {
        setSupportActionBar(mDefaultToolbar);
        mCurrentToolbar = mDefaultToolbar;
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        Log.d(TAG, "onNewIntent()");
        processInputIntent(intent, null);
    }

    private void processInputIntent(Intent intent, @Nullable Bundle savedInstanceState) {
        Log.d(TAG, "processInputIntent()");
        final String newItemsId = intent.getStringExtra(NewItemsConstants.KEY_NEW_ITEMS_ID);
        loadInitialFragment(savedInstanceState, newItemsId);
    }

    private void prepareAppPreferences() {
        getLifecycle().addObserver(mObservableAppPreferences);
        mObservableAppPreferences.getUpdateCheckConfigLiveData().observe(this, this::onUpdateCheckConfigChanged);
    }

    // TODO: инкапсулировать?...
    // FIXME: в случае неудачи, настройка должна возвращаться назад!
    private void onUpdateCheckConfigChanged(UpdateCheckConfig updateCheckConfig) {
        if (updateCheckConfig.isEnabled()) {
            CheckForUpdatesSchedulingHelper.enableUpdatesChecking(this, updateCheckConfig)
                    .observe(this, opState -> {
                        switch (opState) {
                            case SUCCESS:
                                showToast(R.string.updates_check_is_scheduled);
                                break;
                            case ERROR:
                                break;
                            default:
                                break;
                        }
                    });
        }
        else {
            CheckForUpdatesSchedulingHelper.disableUpdatesChecking(this)
                    .observe(this, opState -> {
                        switch (opState) {
                            case SUCCESS:
                                showToast(R.string.updates_check_is_unscheduled);
                                break;
                            case ERROR:
                                break;
                            default:
                                break;
                        }
                    });
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        mItemEventsDispatcher.activate();
        mEventBus.register(this);
    }

    @Override
    protected void onStop() {
        super.onStop();
        mItemEventsDispatcher.deactivate();
        mEventBus.unregister(this);

    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        mYandexAuthHelper.processAuthResult(requestCode, resultCode, data);
        super.onActivityResult(requestCode, resultCode, data);
    }


    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        mPermissionDialogIsShown = true;
        MainActivityPermissionsDispatcher.onRequestPermissionsResult(this, requestCode, grantResults);
    }

    @Override
    public boolean onSupportNavigateUp() {
        mFragmentManager.popBackStack();
        return true;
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
    public boolean onKeyUp(int keyCode, KeyEvent event) {
        if (KeyEvent.KEYCODE_DEL == keyCode) {
            mFragmentManager.popBackStack();
            return true;
        }
        return super.onKeyUp(keyCode, event);
    }

    // Просмотр элемента
    @Subscribe
    public void onItemViewRequest(ItemAction.See event) {
        displayItem(event.cloudItem);
    }


    // Запросы на начало и прекращение записи
    @Subscribe(sticky = true)
    public void onRecordingStartRequested(ItemAction.StartRecordingComment event) {
        MainActivityPermissionsDispatcher.startRecordingAudioWithPermissionCheck(this, event.cloudItem);
    }

    @Subscribe(sticky = true)
    public void onRecordingStopRequested(ItemAction.StopRecordingComment event) {
        mCommentRecorder2.stopRecording();
    }

    @Subscribe
    public void onPanoramaViewRequested(ItemAction.PanoramaView event) {
        displayPanorama(event.cloudItem);
    }

    private void displayPanorama(@NonNull CloudItem cloudItem) {

        final String imageFilePath = cloudItem.getImageFilePath();

        if (null != imageFilePath) {
            Uri fileUri = Uri.fromFile(new File(cloudItem.getImageFilePath()));

            Intent intent = new Intent(this, PanoramaViewerActivity.class);
            intent.setData(fileUri);

            startActivity(intent);
        }
        else {
            showToast(getString(R.string.ERROR_there_is_no_image_file));
        }
    }


    // Начало и прекращение записи
    @Subscribe(sticky = true)
    public void onRecordingStarted(RecordingEvent.Started event) {
//        mScreenOrientationLocker.lockOrientation();
        mRecorderViewController.showRecorderView();
    }

    @Subscribe(sticky = true)
    public void onRecordingStopped(RecordingEvent.Stopped event) {
        mRecorderViewController.hideRecorderView();
//        mScreenOrientationLocker.restoreOrientation();
    }

    @Subscribe
    public void onRecordingError(RecordingEvent.Error event) {
        // FIXME: дублирование кода
        mRecorderViewController.hideRecorderView();
//        mScreenOrientationLocker.restoreOrientation();
        showToast(getString(R.string.recording_error, ExceptionUtils.getErrorMessage(event.getThrowable())));
    }

    private void second_prepareLayout() {
        mBinding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(mBinding.getRoot());
        mDefaultToolbar = mBinding.toolbarInclude.toolbar;
    }

    private void prepareViewModels() {
        mPageTitleViewModel = DaggerViewModelsHelper.get(this, PageTitleViewModel.class);
        mPageTitleViewModel.getPageTitle().observe(this, this::setTitle);

        mNavigationViewModel = DaggerViewModelsHelper.get(this, NavigationViewModel.class);
        mNavigationViewModel.getNavigationEvents().observe(this, this::onNewNavigationEvent);
    }

    private void prepareFragments(@Nullable Bundle savedInstanceState) {

        mFragmentManager = getSupportFragmentManager();

        mFragmentLifecycleCallback = new FragmentManager.FragmentLifecycleCallbacks() {
            @Override
            public void onFragmentViewCreated(@NonNull FragmentManager fm, @NonNull Fragment f, @NonNull View v, @Nullable Bundle savedInstanceState) {
                super.onFragmentViewCreated(fm, f, v, savedInstanceState);

                if (f instanceof HasToolbar) {
                    mCurrentToolbar = ((HasToolbar) f).getToolbar();
                    mDefaultToolbar.setVisibility(View.GONE);
                }
                else {
                    mCurrentToolbar = mDefaultToolbar;
                    mDefaultToolbar.setVisibility(View.VISIBLE);
                }

                setSupportActionBar(mCurrentToolbar);

                if (f instanceof HasToolbarColor)
                    applyToolbarColor((HasToolbarColor) f);
                else
                    restoreDefaultToolbarColor();
            }

            @Override
            public void onFragmentAttached(@NonNull FragmentManager fm, @NonNull Fragment f, @NonNull Context context) {
                super.onFragmentAttached(fm, f, context);

                if (f instanceof FullScreenToggler)
                    subscribeToFragmentFullScreenRequests((FullScreenToggler) f);
            }

            @Override
            public void onFragmentDetached(@NonNull FragmentManager fm, @NonNull Fragment f) {
                super.onFragmentDetached(fm, f);

                if (f instanceof FullScreenToggler)
                    unsubscribeToFragmentFullScreenRequests((FullScreenToggler) f);
            }

            @Override
            public void onFragmentResumed(@NonNull FragmentManager fm, @NonNull Fragment f) {
                super.onFragmentResumed(fm, f);
                // TODO: это перенести в onFragmentCreated() ?
                mCurrentFragment = f;
                updatePageTitle(f);
                updateMenu();
                updateHomeButton(fm);
            }
        };

        mFragmentManager.registerFragmentLifecycleCallbacks(mFragmentLifecycleCallback, false);
    }

    private void applyToolbarColor(HasToolbarColor hasToolbarColor) {
        if (null != mCurrentToolbar) {
            final int bgColor = getResources().getColor(hasToolbarColor.getBackgroundColor());
            final int titleColor = getResources().getColor(hasToolbarColor.getTitleColor());
            mCurrentToolbar.setBackgroundColor(bgColor);
            mCurrentToolbar.setTitleTextColor(titleColor);
        }
    }

    private void restoreDefaultToolbarColor() {
        if (null != mCurrentToolbar) {
            final int bgColor = MaterialColors.getColor(this, androidx.appcompat.R.attr.colorPrimary, -1);
            final int titleColor = MaterialColors.getColor(this, androidx.appcompat.R.attr.titleTextColor, -1);
            if (bgColor >= 0)
                mCurrentToolbar.setBackgroundColor(bgColor);
            if (titleColor >= 0)
                mCurrentToolbar.setTitleTextColor(bgColor);
        }
    }


    private void subscribeToFragmentFullScreenRequests(FullScreenToggler fullScreenToggler) {
        fullScreenToggler.setFullScreenToggleCallback(this);
    }

    private void unsubscribeToFragmentFullScreenRequests(FullScreenToggler fullScreenToggler) {
        fullScreenToggler.setFullScreenToggleCallback(null);
    }

    private void prepareCommentRecorder() {
        final AudioRecorder audioRecorder = new SimpleAudioRecorder();

        final SoundFileStateDAO soundFileStateDAO = App.getAppDatabase(this).getSoundFileStateDAO();
        final SoundStateChanger soundStateChanger = new SoundStateChanger(soundFileStateDAO);

//        final File soundDir = new File(getCacheDir(), DirsConfig.SOUND_DIR_NAME);
//        final FileNameGenerator soundLocalFileNameGenerator = new SoundLocalFileNameGenerator(RecorderConfig.FILE_EXTENSION);
//        final SoundLocalDataSource2 soundLocalDataSource2 = new SoundLocalDataSource2(soundDir, soundLocalFileNameGenerator);
        final SoundLocalDataSource2 soundLocalDataSource2 = App.getAppComponentStatic().getSoundLocalDataSource2();

        final File tempDir = new File(getCacheDir(), DirsConfig.TEMP_DIR_NAME);
        final FileNameGenerator tempFileNameGenerator = new TempFileNameGenerator(TempFileConfig.FILE_EXTENSION);
        final TempFileCreator2 tempFileCreator2 = new TempFileCreator2(tempDir, tempFileNameGenerator);

        final SoundUploadingStarter soundUploadingStarter = App.getAppComponentStatic().getSoundUploadingStarter();

        mCommentRecorder2 = new CommentRecorder2(audioRecorder, soundLocalDataSource2, soundStateChanger,
                tempFileCreator2, soundUploadingStarter, mEventBus);
    }


    private void loadInitialFragment(@Nullable final Bundle savedInstanceState,
                                     @Nullable final String newItemsId) {
        if (null != savedInstanceState)
            return;

        /*if (!App.preferences().getPreparationIsDone()) {
            setFragment(FirstRunFragment.create());
            return;
        }*/

        if (null != newItemsId)
            setFragment(TabbedFragment.create(newItemsId));
        else
            setFragment(TabbedFragment.create());
    }

    private void loadNewItemsFragment(final String newItemsId) {
        setFragment(NewItemsWithIdFragment.create(newItemsId));
    }


    private void displayItem(CloudItem cloudItem) {
        Bundle arguments = new Bundle();
        arguments.putString(ItemViewingFragment.ITEM_ID, cloudItem.id);

        ItemViewingFragment fragment = ItemViewingFragment.create(cloudItem.id);

        loadFragment(fragment);
    }

    /**
     * Отображает фрагмент, очищая стопку фрагментов.
     * @param fragment
     */
    private void setFragment(@NonNull Fragment fragment) {

        mFragmentManager.clearBackStack(null);

        mFragmentManager.beginTransaction()
                .setReorderingAllowed(false)
                .replace(R.id.fragmentContainerView, fragment, null)
                .commitNow();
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


    private void updatePageTitle(Fragment fragment) {
        if (fragment instanceof HasCustomTitle)
            setTitle(((HasCustomTitle) fragment).getTitle());
    }

    private void updateHomeButton(FragmentManager fm) {
        final ActionBar actionBar = getSupportActionBar();
        if (null != actionBar)
            actionBar.setDisplayHomeAsUpEnabled(fm.getBackStackEntryCount() > 0);
    }


    private void onNewNavigationEvent(NavigationDirection navigationDirection) {
        switch (navigationDirection) {
            case MAIN_SCREEN:
                setFragment(TabbedFragment.create());
                break;
            case EXIT:
                finishAndRemoveTask();
                break;
            case APP_SETTINGS:
                loadFragment(SettingsFragment.create());
                break;
            default:
                EnumUtils.throwUnknownValue(navigationDirection);
        }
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

    private void first_prepareItemEventsDispatcher() {
        mItemEventsDispatcher = App.getAppComponentStatic().getInputEventsDispatcher();
    }

    private void updateMenu() {
        generateMenu();
        updateIndividualMenuItems();
    }

    private void generateMenu() {

        if (null == mCurrentToolbar)
            return;

        final Menu menu = mCurrentToolbar.getMenu();
        menu.clear();

        getMenuInflater().inflate(R.menu.app_properties, menu);

        if (mCurrentFragment instanceof HasCustomActions) {
            final CustomMenuAction[] customActions = ((HasCustomActions) mCurrentFragment).getCustomActions();
            MenuHelper.generateMenu(this, menu, customActions, false);
        }
    }

    private void updateIndividualMenuItems() {

        if (null == mCurrentToolbar)
            return;

        final Menu menu = mCurrentToolbar.getMenu();

        if (mAppPreferences.hasYandexAuthToken())
            MenuHelper.updateMenuItem(menu,
                    R.id.actionAuthorization,
                    R.drawable.ic_logout,
                    R.string.MENU_ITEM_logout,
                    this::logout);
        else
            MenuHelper.updateMenuItem(menu,
                    R.id.actionAuthorization,
                    R.drawable.ic_login,
                    R.string.MENU_ITEM_login,
                    this::login);
    }


    private void login() {
        mYandexAuthHelper.beginAuthorization();
    }

    private void logout() {
        mAppPreferences.clearYandexAuthToken();
    }


    private void openAppProperties() {
        Intent intent = new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        intent.setData(Uri.parse("package:" + getPackageName()));
        startActivity(intent);
    }


    @NeedsPermission(Manifest.permission.RECORD_AUDIO)
    void startRecordingAudio(CloudItem cloudItem) {

        if (mPermissionDialogIsShown) {
            mPermissionDialogIsShown = false;
            showAudioRecordingRepeatHint();
            return;
        }

        try {
            mCommentRecorder2.startRecording(cloudItem);
        }
        catch (CommentRecorder2.CommentRecorderException e) {
            showToast(ExceptionUtils.getErrorMessage(e));
            Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
        }
    }

    private void showAudioRecordingRepeatHint() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.AUDIO_RECORDING_repeat_recording_for_the_first_time_hint)
                .setMessage("")
                .create()
                .show();
    }


    private void askForInitialPermissions() {
        MainActivityPermissionsDispatcher.askForNotificationPermissionWithPermissionCheck(this);
    }

    @RequiresApi(api = Build.VERSION_CODES.TIRAMISU)
    @NeedsPermission(Manifest.permission.POST_NOTIFICATIONS)
    void askForNotificationPermission() {}


    @Override
    public void onToggleFullScreenRequested() {
        mFullScreenHelper2.toggleFullScreen();
    }

    @Override
    public void onFitDeviceScreenChanged(Insets insets, boolean isFitted) {
        ViewMarginsAdjustmentHelper.adjustTopMarginToInsets(mCurrentToolbar, insets);
    }

    @Override
    public void onIsFullScreenChanged(boolean isFullScreen) {
        if (isFullScreen) {
//            mToolbarShowHideHelper.hideToolbarWithAnimation();
            getSupportActionBar().hide();
        }
        else {
//            mToolbarShowHideHelper.showToolbarWithAnimation();
            getSupportActionBar().show();
        }
    }
}