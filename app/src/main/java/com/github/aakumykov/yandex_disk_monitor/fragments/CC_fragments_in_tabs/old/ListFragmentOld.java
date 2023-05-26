package com.github.aakumykov.yandex_disk_monitor.fragments.CC_fragments_in_tabs.old;

import android.Manifest;
import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModelProvider;
import androidx.preference.PreferenceManager;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.RecyclerView;

import com.github.aakumykov.yandex_disk_monitor.App;
import com.github.aakumykov.yandex_disk_monitor.app_preferences.AppPreferences;
import com.github.aakumykov.yandex_disk_monitor.audio_comment_recorder.comment_recorder.CommentRecorder;
import com.github.aakumykov.yandex_disk_monitor.audio_comment_recorder.comment_recorder.CommentRecorderCallbacks;
import com.github.aakumykov.yandex_disk_monitor.audio_comment_recorder.recorder_view_model2.RecorderEvent;
import com.github.aakumykov.yandex_disk_monitor.audio_comment_recorder.recorder_view_model2.RecorderViewModel;
import com.github.aakumykov.yandex_disk_monitor.basics.BasicFragment;
import com.github.aakumykov.yandex_disk_monitor.config.RecorderConfig;
import com.github.aakumykov.yandex_disk_monitor.databinding.FragmentListBinding;
import com.github.aakumykov.yandex_disk_monitor.fragments.ListFragmentOldPermissionsDispatcher;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasCustomTitle;
import com.github.aakumykov.yandex_disk_monitor.interfaces.ItemInteractionListener;
import com.github.aakumykov.yandex_disk_monitor.interfaces.Navigator;
import com.github.aakumykov.yandex_disk_monitor.interfaces.ScrollStoppableLayoutManager;
import com.github.aakumykov.yandex_disk_monitor.interfaces.TextMessage;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.other.CustomTouchListener;
import com.github.aakumykov.yandex_disk_monitor.other.ScreenPreferences;
import com.github.aakumykov.yandex_disk_monitor.recycler_view.GridAdapterOld;
import com.github.aakumykov.yandex_disk_monitor.recycler_view.StoppableGridLayoutManager;
import com.github.aakumykov.yandex_disk_monitor.states.list.list_state.BusyListState;
import com.github.aakumykov.yandex_disk_monitor.states.list.list_state.ErrorListState;
import com.github.aakumykov.yandex_disk_monitor.states.list.list_state.ListState;
import com.github.aakumykov.yandex_disk_monitor.utils.EnumUtils;
import com.github.aakumykov.yandex_disk_monitor.utils.ScreenUtils;
import com.github.aakumykov.yandex_disk_monitor.view_models.interaction.ItemClicksViewModel;
import com.github.aakumykov.yandex_disk_monitor.view_models.interaction.ItemInteractionViewModel;
import com.github.aakumykov.yandex_disk_monitor.view_models.interaction.PageInteractionViewModel;
import com.github.aakumykov.yandex_disk_monitor.view_models.list_view_model.ListViewModel;

import java.io.File;
import java.util.List;

import permissions.dispatcher.NeedsPermission;
import permissions.dispatcher.RuntimePermissions;

@RuntimePermissions
public abstract class ListFragmentOld extends BasicFragment implements
        ItemInteractionListener, HasCustomTitle, CommentRecorderCallbacks {

    private static final String TAG = ListFragmentOld.class.getSimpleName();
    private FragmentListBinding mViewBinding;
    private ListViewModel mListViewModel;
    private RecorderViewModel mRecorderViewModel;
    private GridAdapterOld mGridAdapter;
    private ItemClicksViewModel mItemClicksViewModel;
    private ScreenPreferences mScreenPreferences;
    @Nullable private CloudItem mLastItemInList;
    private AppPreferences mAppPreferences;
    private CommentRecorder mCommentRecorder;
    private int mCurrentScreenOrientation;
    private RecyclerView.LayoutManager mLayoutManager;
    private boolean mIsRecordingNow = false;
    private boolean mPermissionDialogWasShown = false;
    private ItemInteractionViewModel mItemInteractionViewModel;
    private PageInteractionViewModel mPageInteractionViewModel;
    private CustomTouchListener mCustomTouchListener;


    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        mViewBinding = FragmentListBinding.inflate(inflater, container, false);

        final ViewModelProvider daggerViewModelProvider = new ViewModelProvider(requireActivity(), daggerViewModelsFactory());

        mListViewModel = daggerViewModelProvider.get(ListViewModel.class);
        mItemInteractionViewModel = daggerViewModelProvider.get(ItemInteractionViewModel.class);
        mPageInteractionViewModel = daggerViewModelProvider.get(PageInteractionViewModel.class);

        mListViewModel.setNavigator((Navigator) requireActivity());

        prepareCommentRecorder();

        prepareRecorderViewModel();

        mItemClicksViewModel = new ViewModelProvider(requireActivity()).get(ItemClicksViewModel.class);

        prepareAppPreferences();
        prepareCustomTouchListener();
        prepareListAdapter();

        mScreenPreferences = new ScreenPreferences(
                requireContext().getResources(),
                PreferenceManager.getDefaultSharedPreferences(requireContext()));

        final int colsCount = ScreenUtils.isPortraitMode(requireContext()) ?
                mScreenPreferences.portraitColsCount() : mScreenPreferences.landscapeColsCount();

        mLayoutManager = new StoppableGridLayoutManager(requireContext(), colsCount);

        mViewBinding.recyclerView.setLayoutManager(mLayoutManager);

        mViewBinding.recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);

                if (RecyclerView.SCROLL_STATE_IDLE != newState)
                    mCustomTouchListener.onParentViewScrolling();
            }
        });

        DividerItemDecoration hItemDecoration = new DividerItemDecoration(requireContext(),
                DividerItemDecoration.HORIZONTAL);

        DividerItemDecoration vItemDecoration = new DividerItemDecoration(requireContext(),
                DividerItemDecoration.VERTICAL);

        mViewBinding.recyclerView.addItemDecoration(hItemDecoration);
        mViewBinding.recyclerView.addItemDecoration(vItemDecoration);

        mListViewModel.getToastLiveData().observe(getViewLifecycleOwner(), this::onNewToast);
        mListViewModel.getListStateLiveData().observe(getViewLifecycleOwner(), this::onListStateChanged);

        mViewBinding.swipeRefreshLayout.setOnRefreshListener(this::onRefreshRequested);

        mViewBinding.loadMoreButton.setOnClickListener(this::onLoadMoreClicked);

        return mViewBinding.getRoot();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        mPermissionDialogWasShown = true;
        ListFragmentOldPermissionsDispatcher.onRequestPermissionsResult(this, requestCode, grantResults);
    }

    private void prepareCommentRecorder() {
        mCommentRecorder = new CommentRecorder(new File(requireContext().getCacheDir(), RecorderConfig.CACHE_DIR_NAME));
        mCommentRecorder.setCallbacks(this);
    }

    private void prepareRecorderViewModel() {
        // FIXME: чтобы фрагменты общались, нужно хранить ViewModel в Activity. А нужен ли такой ЖЦ?
        mRecorderViewModel = new ViewModelProvider(requireActivity(), daggerViewModelsFactory()).get(RecorderViewModel.class);
        mRecorderViewModel.getRecorderEventLiveData().observe(getViewLifecycleOwner(), this::onNewRecorderEvent);
    }

    private void prepareCustomTouchListener() {
        mCustomTouchListener = new CustomTouchListener(false,
                true, false);
    }

    private void prepareListAdapter() {

        mGridAdapter = new GridAdapterOld(null != mAppPreferences.getYandexAuthToken(),
                this,
                mCustomTouchListener,
                mItemInteractionViewModel,
                mPageInteractionViewModel,
                getViewLifecycleOwner());

        mViewBinding.recyclerView.setAdapter(mGridAdapter);
    }

    private void prepareAppPreferences() {
        mAppPreferences = App.getAppComponentStatic().getAppPreferences();
        mAppPreferences.getAuthTokenLiveData().observe(getViewLifecycleOwner(), this::onAuthTokenChanged);
    }

    private void onAuthTokenChanged(String authToken) {
        mGridAdapter.setIsAuthorized(null != authToken);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        mViewBinding = null;
    }

    @Override
    public void onStart() {
        super.onStart();
        getListLiveData().observe(this, this::onListChanged);
    }

    @Override
    public void onStop() {
        super.onStop();
        getListLiveData().removeObserver(this::onListChanged);
        mAppPreferences.getAuthTokenLiveData().removeObserver(this::onAuthTokenChanged);
    }

    // Методы, использующиеся в классах-потомках
    protected abstract LiveData<List<CloudItem>> getListLiveData();

    protected ListViewModel viewModel() {
        return mListViewModel;
    }


    // Методы обработки подписок
    protected void onListChanged(List<CloudItem> cloudItemList) {

        if (0 == cloudItemList.size())
            mLastItemInList = null;
        else
            mLastItemInList = cloudItemList.get(cloudItemList.size()-1);

        mGridAdapter.setList(cloudItemList);
    }

    private void onListStateChanged(ListState listState) {
        switch (listState.mode) {
            case IDLE:
                setIdleListState();
                break;
            case PROGRESS:
                setProgressListState((BusyListState) listState);
                break;
            case ERROR:
                setErrorListState((ErrorListState) listState);
                break;
            default:
                EnumUtils.throwUnknownValue(listState.mode);
        }
    }

    private void onNewToast(TextMessage textMessage) {
        showToast(textMessage.getText(requireContext()));
    }


    // Методы изменения интерфейса
    private void setIdleListState() {
        hideRefreshing();
    }

    private void setProgressListState(BusyListState progressPageState) {
        showRefreshing();
    }

    private void setErrorListState(ErrorListState errorPageState) {
        hideRefreshing();
        // TODO: отображать именно как ошибку
        showToast(errorPageState.getMessage());
    }


    private void showRefreshing() {
        mViewBinding.swipeRefreshLayout.setRefreshing(true);
    }

    private void hideRefreshing() {
        mViewBinding.swipeRefreshLayout.setRefreshing(false);
    }



    // Реализация интерфейса ItemInteractionListener
    @Override
    public void onItemClicked(CloudItem cloudItem) {
//        if (cloudItem.hasImage())
        if (!mIsRecordingNow)
            mItemClicksViewModel.sendItemClick(cloudItem);
//        else
//            showToast(R.string.LIST_FRAGMENT_image_not_loaded_yet);
    }

    @Override
    public boolean onItemLongClicked(CloudItem cloudItem) {
        if (!mCommentRecorder.isRecordingNow())
            mRecorderViewModel.onStartRecordingRequested(cloudItem);
        return true;
    }

    @Override
    public void onItemTouchedDown(CloudItem cloudItem) {

    }

    @Override
    public void onItemTouchedUp(CloudItem cloudItem) {
        mRecorderViewModel.onStopRecordingRequested();
    }



    // Другие методы
    private void onRefreshRequested() {
        mListViewModel.refreshList();
    }

    protected abstract void onLoadMoreClicked(View view);

    @Nullable
    protected CloudItem getLastItem() {
        return mLastItemInList;
    }


    private void onNewRecorderEvent(RecorderEvent recorderEvent) {

        final RecorderEvent.Mode mode = recorderEvent.getMode();

        switch (mode) {
            case START_REQUESTED:
                ListFragmentOldPermissionsDispatcher.requestAudioRecordingWithPermissionCheck(this, recorderEvent.getTargetCloudItem());
                break;

            case STOP_REQUESTED:
                stopRecording();
                break;

            // FIXME: дублирующаяся функциональность?...
            // И да, и нет. Нет, потому что эти события должны приходить после поворота экрана
            case IS_STARTED:
            case IS_STOPPED:
                break;

            case ERROR:
                showToast(((RecorderEvent.Error) recorderEvent).getErrorMessage(requireContext()));
                break;

            default:
                EnumUtils.throwUnknownValue(mode);
        }
    }

    @NeedsPermission(Manifest.permission.RECORD_AUDIO)
    void requestAudioRecording(CloudItem cloudItem) {
        /* При отображении диалога запроса разрешений происходит событие ввода "TOUCHED UP",
         * в результате которого останавливается работа рекодера. Инициирую долгое нажатие повторно. */
        if (mPermissionDialogWasShown) {
            mPermissionDialogWasShown = false;
            onItemLongClicked(cloudItem);
        }
        else
            startRecording(cloudItem);
    }

    private void startRecording(CloudItem cloudItem) {
        if (!mCommentRecorder.isRecordingNow())
            mCommentRecorder.startRecording(cloudItem);
    }

    void stopRecording() {
        mCommentRecorder.stopRecording();
    }


    // CommentRecorder2.Callbacks
    @Override
    public void onCommentRecordingStarted(@NonNull CloudItem cloudItem) {
        mIsRecordingNow = true;
        freezeScreen();
    }

    @Override
    public void onCommentRecordingFinished(@NonNull CloudItem cloudItem, @NonNull File recordedFile) {
        mIsRecordingNow = false;
        unfreezeScreen();
    }

    @Override
    public void onCommentRecordingError(@NonNull CloudItem cloudItem, @NonNull Throwable error) {
        mIsRecordingNow = false;
        unfreezeScreen();
    }

    @Override
    public void onCommentSoundAmplitudeChanged(double amplitudeValue) {

    }


    private void freezeScreen() {
        lockScreenOrientation();
        disablePageRefreshing();
        disablePageScrolling();
        showRecorderView();
    }

    private void unfreezeScreen() {
        unlockScreenOrientation();
        enablePageRefreshing();
        enablePageScrolling();
        hideRecorderView();
    }


    private void disablePageRefreshing() {
        mViewBinding.swipeRefreshLayout.setEnabled(false);
        mViewBinding.swipeRefreshLayout.setRefreshing(false);
    }

    private void enablePageRefreshing() {
        mViewBinding.swipeRefreshLayout.setEnabled(true);
        // .setRefreshing(true) делать не надо, ибо это отобразит "крутилку" ожидания.
    }


    private void lockScreenOrientation() {
        mCurrentScreenOrientation = requireActivity().getRequestedOrientation();
        requireActivity().setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LOCKED);
    }

    private void unlockScreenOrientation() {
        requireActivity().setRequestedOrientation(mCurrentScreenOrientation);
    }


    private void disablePageScrolling() {
        if (mLayoutManager instanceof ScrollStoppableLayoutManager)
            ((ScrollStoppableLayoutManager) mLayoutManager).disableScroll();
    }

    private void enablePageScrolling() {
        if (mLayoutManager instanceof ScrollStoppableLayoutManager)
            ((ScrollStoppableLayoutManager) mLayoutManager).enableScroll();
    }

    private void showRecorderView() {
        mViewBinding.recorderView.animate()
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(300L)
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .start();
    }

    private void hideRecorderView() {
        mViewBinding.recorderView.animate()
                .scaleX(0f)
                .scaleY(0f)
                .setDuration(300L)
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .start();
    }
}
