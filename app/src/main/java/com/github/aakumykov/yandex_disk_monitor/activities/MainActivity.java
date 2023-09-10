package com.github.aakumykov.yandex_disk_monitor.activities;

import android.Manifest;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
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
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.github.aakumykov.full_screen_helper.FullScreenController;
import com.github.aakumykov.full_screen_helper.FullScreenHelper;
import com.github.aakumykov.full_screen_helper.FullScreenState;
import com.github.aakumykov.full_screen_helper.ViewMarginsAdjustmentHelper;
import com.github.aakumykov.panorama_fragment.start_screen.PanoramaViewerActivity;
import com.github.aakumykov.simple_audio_recorder.AudioRecorder;
import com.github.aakumykov.simple_audio_recorder.SimpleAudioRecorder;
import com.github.aakumykov.yandex_disk_monitor.App;
import com.github.aakumykov.yandex_disk_monitor.ItemAction;
import com.github.aakumykov.yandex_disk_monitor.ItemEventsDispatcher;
import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.RecorderViewController;
import com.github.aakumykov.yandex_disk_monitor.RecordingEvent;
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
import com.github.aakumykov.yandex_disk_monitor.event_bus.FullScreenToggleEvent;
import com.github.aakumykov.yandex_disk_monitor.file_data_source.SoundLocalDataSource2;
import com.github.aakumykov.yandex_disk_monitor.file_data_source.file_name_generator.FileNameGenerator;
import com.github.aakumykov.yandex_disk_monitor.fragments.bb_main_activity_tabs.TabbedFragment;
import com.github.aakumykov.yandex_disk_monitor.fragments.cc_fragments_in_tabs.NewItemsWithIdFragment;
import com.github.aakumykov.yandex_disk_monitor.fragments.dd_item_viewing_fragment.ItemViewingFragment;
import com.github.aakumykov.yandex_disk_monitor.fragments.ss_settings.SettingsFragment;
import com.github.aakumykov.yandex_disk_monitor.interfaces.FullScreenStateConsumer;
import com.github.aakumykov.yandex_disk_monitor.interfaces.FullScreenableFragment;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasCustomActions;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasCustomTitle;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasToolbar;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasTransparentToolbar;
import com.github.aakumykov.yandex_disk_monitor.interfaces.NotFitsSystemBars;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.other.CustomMenuAction;
import com.github.aakumykov.yandex_disk_monitor.repository.room.SoundFileDAO;
import com.github.aakumykov.yandex_disk_monitor.utils.CheckForUpdatesSchedulingHelper;
import com.github.aakumykov.yandex_disk_monitor.utils.DaggerViewModelsHelper;
import com.github.aakumykov.yandex_disk_monitor.utils.EnumUtils;
import com.github.aakumykov.yandex_disk_monitor.utils.MenuHelper;
import com.github.aakumykov.yandex_disk_monitor.utils.ScreenOrientationLocker;
import com.github.aakumykov.yandex_disk_monitor.utils.YandexDiskShareInfoHelperStarter;
import com.github.aakumykov.yandex_disk_monitor.view_models.PageTitleViewModel;
import com.github.aakumykov.yandex_disk_monitor.view_models.global_actions.GlobalAction;
import com.github.aakumykov.yandex_disk_monitor.view_models.global_actions.GlobalActionsViewModel;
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
{
    private static final String TAG = MainActivity.class.getSimpleName();
    private static final String KEY_IS_FULL_SCREEN = "IS_FULL_SCREEN";
    private static final String KEY_FITS_SYSTEM_BARS = "FITS_SYSTEM_BARS";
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
    private GlobalActionsViewModel mGlobalActionsViewModel;
    private FragmentManager.FragmentLifecycleCallbacks mFragmentLifecycleCallback;
    @Nullable private Fragment mCurrentFragment;

    private final AppPreferences mAppPreferences = App.getAppComponentStatic().getAppPreferences();
    private final ObservableAppPreferences mObservableAppPreferences = App.getAppComponentStatic().getObservableAppPreferences();

    private ItemEventsDispatcher mItemEventsDispatcher;
    private YandexAuthHelper mYandexAuthHelper;

    private boolean mPermissionDialogIsShown = false;

    private FullScreenHelper mFullScreenHelper;
    private FullScreenController mFullScreenController;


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

        final String currentResourceKey = mAppPreferences.getResourceKey();
        if (!TextUtils.isEmpty(currentResourceKey))
            TEMP_requestYandexShareInfo();

        prepareFullScreenHelper();

        mFullScreenHelper.onCreate(savedInstanceState);

        mRecorderViewController = new RecorderViewController(mBinding.recorderView);
        mScreenOrientationLocker = new ScreenOrientationLocker(this);

        askForInitialPermissions();

        // FIXME: немного нелогичные название и функция
        processInputIntent(getIntent(), savedInstanceState);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        processInputIntent(intent, null);
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        mFullScreenHelper.onSaveInstanceState(outState);
    }


    private void TEMP_requestYandexShareInfo() {
        new YandexDiskShareInfoHelperStarter(MainActivity.this, MainActivity.this)
                .startGettingShareInfo();
    }

    private void prepareFullScreenHelper() {
        mFullScreenController = new FullScreenController(this);
        mFullScreenController.getFullScreenState().observe(this, this::onFullScreenStateChanged);
        mFullScreenHelper = new FullScreenHelper(KEY_IS_FULL_SCREEN, KEY_FITS_SYSTEM_BARS, mFullScreenController);
    }

    private void prepareToolbar() {
        setSupportActionBar(mDefaultToolbar);
        mCurrentToolbar = mDefaultToolbar;
    }

    private void processInputIntent(Intent intent, @Nullable Bundle savedInstanceState) {

        if (Intent.ACTION_VIEW.equals(intent.getAction()))
            processNewYandexDiskURL(intent.getData());

        final String newItemsId = intent.getStringExtra(NewItemsConstants.KEY_NEW_ITEMS_ID);
        loadInitialFragment(savedInstanceState, newItemsId);
    }

    private void processNewYandexDiskURL(Uri intentData) {

        final String currentResourceKey = mAppPreferences.getResourceKey();
        final String newResourceKey = intentData.toString();

        if (TextUtils.isEmpty(currentResourceKey)) {
            mAppPreferences.setResourceKey(newResourceKey);
            TEMP_requestYandexShareInfo();
            return;
        }

        if (null != currentResourceKey && currentResourceKey.equals(newResourceKey)) {
            Log.d(TAG, "Current and new resource keys are the same.");
            return; }

        new AlertDialog.Builder(this)
                .setTitle(R.string.DIALOG_resource_url_change_confirmation_title)
                .setPositiveButton(R.string.DIALOG_resource_url_change_confirmation_yes, (dialog, which) -> {
                    mAppPreferences.setResourceKey(newResourceKey);
                    mGlobalActionsViewModel.sendGlobalAction(GlobalAction.REFRESH);
                })
                .setNegativeButton(R.string.DIALOG_resource_url_change_confirmation_no, (dialog, which) -> {})
                .create()
                .show();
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

        mGlobalActionsViewModel = DaggerViewModelsHelper.get(this, GlobalActionsViewModel.class);
//        mGlobalActionsViewModel.getGlobalActions().observe(this, this::onNewGlobalAction);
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

                makeToolbarTransparent((f instanceof HasTransparentToolbar));
            }

            @Override
            public void onFragmentResumed(@NonNull FragmentManager fm, @NonNull Fragment f) {
                super.onFragmentResumed(fm, f);

                mCurrentFragment = f;

                updatePageTitle(f);
                updateMenu();
                updateHomeButton(fm);
                updateFitAndFullScreenState();
            }
        };

        mFragmentManager.registerFragmentLifecycleCallbacks(mFragmentLifecycleCallback, false);
    }

    private void updateFitAndFullScreenState() {
        mFullScreenController.setFitToSystemBars(!(mCurrentFragment instanceof NotFitsSystemBars));

        if (!(mCurrentFragment instanceof FullScreenableFragment))
            mFullScreenController.setFullScreen(false);
    }


    private void makeToolbarTransparent(boolean isTransparent) {
        if (null == mCurrentToolbar)
            return;

        if (isTransparent)
            mCurrentToolbar.setBackgroundResource(R.drawable.shape_gradient_toolbar_bg);
        else {
            final int defaultBgColor = MaterialColors.getColor(this, androidx.appcompat.R.attr.colorPrimary, -1);
            mCurrentToolbar.setBackgroundColor(defaultBgColor);
        }
    }

    private void prepareCommentRecorder() {
        final AudioRecorder audioRecorder = new SimpleAudioRecorder();

        final SoundFileDAO soundFileDAO = App.getAppDatabase(this).getSoundFileDAO();
        final SoundStateChanger soundStateChanger = new SoundStateChanger(soundFileDAO);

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


    @Subscribe
    public void onFullScreenToggleEvent(FullScreenToggleEvent event) {
        mFullScreenController.toggleFullScreen();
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
                .setTitle(R.string.AUDIO_RECORDING_DIALOG_repeat_recording_for_the_first_time_hint)
                .setMessage("")
                .setPositiveButton(R.string.AUDIO_RECORDING_DIALOG_ok, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
//                        dialog.dismiss();
                    }
                })
                .create()
                .show();
    }


    private void askForInitialPermissions() {
        MainActivityPermissionsDispatcher.askForNotificationPermissionWithPermissionCheck(this);
    }

    @RequiresApi(api = Build.VERSION_CODES.TIRAMISU)
    @NeedsPermission(Manifest.permission.POST_NOTIFICATIONS)
    void askForNotificationPermission() {}


    private void onFullScreenStateChanged(FullScreenState fullScreenState) {

        if (mCurrentFragment instanceof FullScreenStateConsumer)
            ((FullScreenStateConsumer) mCurrentFragment).onNewFullScreenState(fullScreenState);

        if (fullScreenState.isFitsSystemWindows)
            ViewMarginsAdjustmentHelper.adjustTopMarginTo(mCurrentToolbar, 0);
        else
            ViewMarginsAdjustmentHelper.adjustTopMarginToInsets(mCurrentToolbar, fullScreenState.insets, 0);

        if (fullScreenState.isFullScreen)
            hideToolbar();
        else
            showToolbar();
    }

    private void showToolbar() {
//        mBinding.toolbarInclude.toolbar.setVisibility(View.VISIBLE);
        ActionBar actionBar = getSupportActionBar();
        if (null != actionBar)
            actionBar.show();
    }

    private void hideToolbar() {
//        mBinding.toolbarInclude.toolbar.setVisibility(View.GONE);
        ActionBar actionBar = getSupportActionBar();
        if (null != actionBar)
            actionBar.hide();
    }

}