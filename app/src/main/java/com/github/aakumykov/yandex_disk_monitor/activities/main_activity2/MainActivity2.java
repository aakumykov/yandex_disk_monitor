package com.github.aakumykov.yandex_disk_monitor.activities.main_activity2;

import android.Manifest;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.github.aakumykov.simple_audio_recorder.AudioRecorder;
import com.github.aakumykov.simple_audio_recorder.SimpleAudioRecorder;
import com.github.aakumykov.yandex_disk_monitor.App;
import com.github.aakumykov.yandex_disk_monitor.ItemAction;
import com.github.aakumykov.yandex_disk_monitor.ItemEventsDispatcher;
import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.RecorderViewController;
import com.github.aakumykov.yandex_disk_monitor.RecordingEvent;
import com.github.aakumykov.yandex_disk_monitor.SoundStateChanger;
import com.github.aakumykov.yandex_disk_monitor.SoundStateDAO;
import com.github.aakumykov.yandex_disk_monitor.TempFileCreator2;
import com.github.aakumykov.yandex_disk_monitor.TempFileNameGenerator;
import com.github.aakumykov.yandex_disk_monitor.basics.BasicActivity;
import com.github.aakumykov.yandex_disk_monitor.comment_recorder.CommentRecorder2;
import com.github.aakumykov.yandex_disk_monitor.config.DirsConfig;
import com.github.aakumykov.yandex_disk_monitor.config.RecorderConfig;
import com.github.aakumykov.yandex_disk_monitor.config.TempFileConfig;
import com.github.aakumykov.yandex_disk_monitor.databinding.ActivityMain2Binding;
import com.github.aakumykov.yandex_disk_monitor.enu.NavigationDirection;
import com.github.aakumykov.yandex_disk_monitor.fragments.ImageViewFragment;
import com.github.aakumykov.yandex_disk_monitor.fragments.ListFragment2;
import com.github.aakumykov.yandex_disk_monitor.fragments.PreparationFragment;
import com.github.aakumykov.yandex_disk_monitor.fragments.TabbedFragment2;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasCustomTitle;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.sound_data_source.SoundLocalDataSource2;
import com.github.aakumykov.yandex_disk_monitor.sound_data_source.file_name_generator.FileNameGenerator;
import com.github.aakumykov.yandex_disk_monitor.sound_data_source.file_name_generator.SoundLocalFileNameGenerator;
import com.github.aakumykov.yandex_disk_monitor.utils.DaggerViewModelsHelper;
import com.github.aakumykov.yandex_disk_monitor.utils.EnumUtils;
import com.github.aakumykov.yandex_disk_monitor.utils.ScreenOrientationLocker;
import com.github.aakumykov.yandex_disk_monitor.view_models.NavigationViewModel;
import com.github.aakumykov.yandex_disk_monitor.view_models.PageTitleViewModel;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.SoundUploadingStarter;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import java.io.File;

import permissions.dispatcher.NeedsPermission;
import permissions.dispatcher.RuntimePermissions;

@RuntimePermissions
public class MainActivity2 extends BasicActivity {

    private static final String TAG = MainActivity2.class.getSimpleName();
    private ActivityMain2Binding mBinding;
    private FragmentManager mFragmentManager;
    private ScreenOrientationLocker mScreenOrientationLocker;
    private RecorderViewController mRecorderViewController;
    private final EventBus mEventBus = App.getAppComponentStatic().getEventBus();
    // ItemEventsDispatcher нужно просто создать.
    private final ItemEventsDispatcher mItemEventsDispatcher = App.getAppComponentStatic().getInputEventManager();
    private CommentRecorder2 mCommentRecorder2;
    private PageTitleViewModel mPageTitleViewModel;
    private NavigationViewModel mNavigationViewModel;
    private FragmentManager.FragmentLifecycleCallbacks mFragmentLifecycleCallback;


    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prepareLayout();
        prepareViewModels();
        prepareFragments(savedInstanceState);
        prepareCommentRecorder();


        mRecorderViewController = new RecorderViewController(mBinding.recorderView);
        mScreenOrientationLocker = new ScreenOrientationLocker(this);
    }

    @Override
    protected void onStart() {
        super.onStart();
        mEventBus.register(this);
    }

    @Override
    protected void onStop() {
        super.onStop();
        mEventBus.unregister(this);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        MainActivity2PermissionsDispatcher.onRequestPermissionsResult(this, requestCode, grantResults);
    }

    @Override
    public boolean onSupportNavigateUp() {
        mFragmentManager.popBackStack();
        return true;
    }


    // Просмотр элемента
    @Subscribe
    public void onItemViewRequest(ItemAction.See event) {
        displayItem(event.cloudItem);
    }


    // Запросы на начало и прекращение записи
    @Subscribe(sticky = true)
    public void onRecordingStartRequested(ItemAction.StartRecordingComment event) {
        MainActivity2PermissionsDispatcher.startRecordingAudioWithPermissionCheck(this, event.cloudItem);
    }

    @Subscribe(sticky = true)
    public void onRecordingStopRequested(ItemAction.StopRecordingComment event) {
        mCommentRecorder2.stopRecording();
    }


    @NeedsPermission(Manifest.permission.RECORD_AUDIO)
    void startRecordingAudio(CloudItem cloudItem) {
        mCommentRecorder2.startRecording(cloudItem);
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


    private void prepareLayout() {
        mBinding = ActivityMain2Binding.inflate(getLayoutInflater());
        setContentView(mBinding.getRoot());
        setSupportActionBar(mBinding.toolbar);
    }

    private void prepareViewModels() {
        mPageTitleViewModel = DaggerViewModelsHelper.get(this, PageTitleViewModel.class);
        mPageTitleViewModel.getPageTitle().observe(this, this::setTitle);

        mNavigationViewModel = DaggerViewModelsHelper.get(this, NavigationViewModel.class);
        mNavigationViewModel.getNavigationDirectionEvents().observe(this, this::onNewNavigationDirection);
    }

    private void prepareFragments(@Nullable Bundle savedInstanceState) {

        mFragmentManager = getSupportFragmentManager();

        mFragmentLifecycleCallback = new FragmentManager.FragmentLifecycleCallbacks() {
            @Override
            public void onFragmentResumed(@NonNull FragmentManager fm, @NonNull Fragment f) {
                super.onFragmentResumed(fm, f);
                updatePageTitle(f);
                updateHomeButton(fm);
            }
        };

        mFragmentManager.registerFragmentLifecycleCallbacks(mFragmentLifecycleCallback, false);

        if (null == savedInstanceState) {
            if (!App.preferences().getPreparationIsDone())
                setFragment(PreparationFragment.create());
            else
                setFragment(TabbedFragment2.create());
        }
    }

    private void prepareCommentRecorder() {
        final AudioRecorder audioRecorder = new SimpleAudioRecorder();

        final SoundStateDAO soundStateDAO = App.getAppDatabase(this).getSoundStateDAO();
        final SoundStateChanger soundStateChanger = new SoundStateChanger(soundStateDAO);

        final File soundDir = new File(getCacheDir(), DirsConfig.SOUND_DIR_NAME);
        final FileNameGenerator soundLocalFileNameGenerator = new SoundLocalFileNameGenerator(RecorderConfig.FILE_EXTENSION);
        final SoundLocalDataSource2 soundLocalDataSource2 = new SoundLocalDataSource2(soundDir, soundLocalFileNameGenerator);

        final File tempDir = new File(getCacheDir(), DirsConfig.TEMP_DIR_NAME);
        final FileNameGenerator tempFileNameGenerator = new TempFileNameGenerator(TempFileConfig.FILE_EXTENSION);
        final TempFileCreator2 tempFileCreator2 = new TempFileCreator2(tempDir, tempFileNameGenerator);

        final SoundUploadingStarter soundUploadingStarter = App.getAppComponentStatic().getSoundUploadingStarter();

        mCommentRecorder2 = new CommentRecorder2(audioRecorder, soundLocalDataSource2, soundStateChanger,
                tempFileCreator2, soundUploadingStarter, mEventBus);
    }


    private void displayItem(CloudItem cloudItem) {
        Bundle arguments = new Bundle();
        arguments.putString(ImageViewFragment.ITEM_ID, cloudItem.id);

        ImageViewFragment imageViewFragment = ImageViewFragment.create();
        imageViewFragment.setArguments(arguments);

        loadFragment(imageViewFragment);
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


    private void onNewNavigationDirection(NavigationDirection navigationDirection) {
        switch (navigationDirection) {
            case MAIN_SCREEN:
                setFragment(ListFragment2.create());
                break;
            case EXIT:
                finish();
                break;
            default:
                EnumUtils.throwUnknownValue(navigationDirection);
        }
    }
}