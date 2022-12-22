package com.github.aakumykov.yandex_disk_monitor.fragments;

import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModelProvider;
import androidx.preference.PreferenceManager;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.RecyclerView;

import com.github.aakumykov.yandex_disk_monitor.App;
import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.app_preferences.AppPreferences;
import com.github.aakumykov.yandex_disk_monitor.audio_comment_recorder.comment_recorder.CommentRecorder;
import com.github.aakumykov.yandex_disk_monitor.audio_comment_recorder.comment_recorder.CommentRecorderCallbacks;
import com.github.aakumykov.yandex_disk_monitor.audio_comment_recorder.view_model.RecorderViewModel;
import com.github.aakumykov.yandex_disk_monitor.basics.BasicFragment;
import com.github.aakumykov.yandex_disk_monitor.config.RecorderConfig;
import com.github.aakumykov.yandex_disk_monitor.databinding.FragmentListBinding;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasCustomTitle;
import com.github.aakumykov.yandex_disk_monitor.interfaces.ItemInteractionListener;
import com.github.aakumykov.yandex_disk_monitor.interfaces.Navigator;
import com.github.aakumykov.yandex_disk_monitor.interfaces.ScrollStoppableLayoutManager;
import com.github.aakumykov.yandex_disk_monitor.interfaces.TextMessage;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.other.ScreenPreferences;
import com.github.aakumykov.yandex_disk_monitor.recorder2.RecorderEvent;
import com.github.aakumykov.yandex_disk_monitor.recorder2.RecorderViewModel2;
import com.github.aakumykov.yandex_disk_monitor.recycler_view.CustomGridLayoutManager;
import com.github.aakumykov.yandex_disk_monitor.recycler_view.ListAdapter;
import com.github.aakumykov.yandex_disk_monitor.states.list.list_state.BusyListState;
import com.github.aakumykov.yandex_disk_monitor.states.list.list_state.ErrorListState;
import com.github.aakumykov.yandex_disk_monitor.states.list.list_state.ListState;
import com.github.aakumykov.yandex_disk_monitor.utils.EnumUtils;
import com.github.aakumykov.yandex_disk_monitor.utils.ScreenUtils;
import com.github.aakumykov.yandex_disk_monitor.view_models.interaction.ItemClicksViewModel;
import com.github.aakumykov.yandex_disk_monitor.view_models.list_view_model.ListViewModel;
import com.google.android.material.snackbar.BaseTransientBottomBar;
import com.google.android.material.snackbar.Snackbar;

import java.io.File;
import java.util.List;

public abstract class ListFragment extends BasicFragment implements
        ItemInteractionListener, HasCustomTitle, CommentRecorderCallbacks {

    private static final String TAG = ListFragment.class.getSimpleName();
    private FragmentListBinding mViewBinding;
    private ListViewModel mListViewModel;
    private RecorderViewModel mRecorderViewModel;
    private RecorderViewModel2 mRecorderViewModel2;
    private ListAdapter mListAdapter;
    private ItemClicksViewModel mItemClicksViewModel;
    private ScreenPreferences mScreenPreferences;
    @Nullable private CloudItem mLastItemInList;
    private AppPreferences mAppPreferences;
    private CommentRecorder mCommentRecorder;
    private int mCurrentScreenOrientation;
    private RecyclerView.LayoutManager mLayoutManager;
    private boolean mIsRecordingNow = false;


    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        mViewBinding = FragmentListBinding.inflate(inflater, container, false);

        mListViewModel = new ViewModelProvider(requireActivity(), daggerViewModelsFactory()).get(ListViewModel.class);

        mListViewModel.setNavigator((Navigator) requireActivity());

        mRecorderViewModel = new ViewModelProvider(requireActivity(), daggerViewModelsFactory()).get(RecorderViewModel.class);

        prepareCommentRecorder();

        prepareRecorderViewModel2();

        mItemClicksViewModel = new ViewModelProvider(requireActivity()).get(ItemClicksViewModel.class);

        prepareAppPreferences();
        prepareListAdapter();

        mScreenPreferences = new ScreenPreferences(
                requireContext().getResources(),
                PreferenceManager.getDefaultSharedPreferences(requireContext()));

        final int colsCount = ScreenUtils.isPortraitMode(requireContext()) ?
                mScreenPreferences.portraitColsCount() : mScreenPreferences.landscapeColsCount();

        mLayoutManager = new CustomGridLayoutManager(requireContext(), colsCount);
        mViewBinding.recyclerView.setLayoutManager(mLayoutManager);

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

        prepareButtons();

        return mViewBinding.getRoot();
    }

    private void prepareButtons() {
        mViewBinding.touchDownButton.setOnClickListener(v -> {
//            showToast("Старт записи");
            mRecorderViewModel2.onStartRecordingRequested(mLastItemInList);

                lockScreenOrientation();
                disablePageRefreshing();
                disablePageScrolling();
                showRecorderView();
        });

        mViewBinding.touchUpButton.setOnClickListener(v -> {
//            showToast("Стоп записи");
            mRecorderViewModel2.onStopRecordingRequested();

                unlockScreenOrientation();
                enablePageRefreshing();
                enablePageScrolling();
                hideRecorderView();
        });
    }

    private void prepareCommentRecorder() {
        mCommentRecorder = new CommentRecorder(new File(requireContext().getCacheDir(), RecorderConfig.CACHE_DIR_NAME));
        mCommentRecorder.setCallbacks(this);
    }

    private void prepareRecorderViewModel2() {
        // FIXME: чтобы фрагменты общались, нужно хранить ViewModel в Activity. А нужен ли такой ЖЦ?
        mRecorderViewModel2 = new ViewModelProvider(requireActivity(), daggerViewModelsFactory()).get(RecorderViewModel2.class);
        mRecorderViewModel2.getRecorderEventLiveData().observe(getViewLifecycleOwner(), this::onNewRecorderEvent);
    }


    private void onNewRecorderEvent(RecorderEvent recorderEvent) {
        final RecorderEvent.Mode mode = recorderEvent.getMode();
        switch (mode) {
            case START_REQUESTED:
//                mCommentRecorder.startRecording(recorderEvent.getTargetCloudItem());

//                showToast("Старт записи");
                Log.d(TAG, "Старт записи");

                // FIXME: временно
                mIsRecordingNow = true;

//                lockScreenOrientation();
//                disablePageRefreshing();
//                disablePageScrolling();
//                showRecorderView();
                break;

            case STOP_REQUESTED:
//                mCommentRecorder.stopRecording();

//                showToast("Стоп записи");
                Log.d(TAG, "Стоп записи");

                // FIXME: временно
                mIsRecordingNow = false;

//                unlockScreenOrientation();
//                enablePageRefreshing();
//                enablePageScrolling();
//                hideRecorderView();
                break;

            // FIXME: дублирующаяся функциональность?...
            case IS_STARTED:
            case IS_STOPPED:
                break;

            case ERROR:
                showRecorderError((RecorderEvent.Error) recorderEvent);
                break;

            default:
                EnumUtils.throwUnknownValue(mode);
        }
    }

    private void showRecorderError(RecorderEvent.Error recorderEvent) {
        showToast(recorderEvent.getErrorMessage(requireContext()));
    }

    private void prepareListAdapter() {

        mListAdapter = new ListAdapter(requireContext(),
                null != mAppPreferences.getYandexAuthToken(),
                this);

        mViewBinding.recyclerView.setAdapter(mListAdapter);
    }

    private void prepareAppPreferences() {
        mAppPreferences = App.getAppComponentStatic().getAppPreferences();
        mAppPreferences.getAuthTokenLiveData().observe(getViewLifecycleOwner(), this::onAuthTokenChanged);
    }

    private void onAuthTokenChanged(String authToken) {
        mListAdapter.setIsAuthorized(null != authToken);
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

        mListAdapter.setList(cloudItemList);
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
        Log.d(TAG, "onItemLongClicked");
        mRecorderViewModel2.onStartRecordingRequested(cloudItem);
        return true;
    }

    @Override
    public void onItemTouchedDown(CloudItem cloudItem) {

    }

    @Override
    public void onItemTouchedUp(CloudItem cloudItem) {
        Log.d(TAG, "onItemTouchedUp");
        mRecorderViewModel2.onStopRecordingRequested();
    }


    @Override
    public void onItemStateClicked(CloudItem cloudItem) {

        String errorMessage = null;

        final String imageError = cloudItem.getImageError();
        final String previewError = cloudItem.getPreviewError();
        final String downloadLinkError = cloudItem.getDownloadLinkError();

        if (null != imageError)
            errorMessage = imageError;
        else if (null != previewError)
            errorMessage = previewError;
        else if (null != downloadLinkError)
            errorMessage = downloadLinkError;

        if (null != errorMessage)
            Snackbar.make(mViewBinding.getRoot(), errorMessage,
                    BaseTransientBottomBar.LENGTH_LONG).show();
    }

    @Override
    public void onRecordClicked(CloudItem cloudItem) {
        mRecorderViewModel.onRecorderStartStopButtonClicked(cloudItem);
    }

    @Override
    public void onSoundIconClicked(CloudItem cloudItem) {
        /*if (OpState.ERROR.equals(cloudItem.getSoundFileState()))
            showLongToast(cloudItem.getSoundError());*/
        showToast(R.string.not_implemented_yet);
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


    // CommentRecorder.Callbacks
    @Override
    public void onCommentRecordingStarted(@NonNull CloudItem cloudItem) {

    }

    @Override
    public void onCommentRecordingFinished(@NonNull CloudItem cloudItem, @NonNull File recordedFile) {
        enablePageRefreshing();
        unlockScreenOrientation();
    }

    @Override
    public void onCommentRecordingError(@NonNull CloudItem cloudItem, @NonNull Throwable error) {
        enablePageRefreshing();
        unlockScreenOrientation();
    }

    @Override
    public void onCommentSoundAmplitudeChanged(double amplitudeValue) {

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
        mViewBinding.recorderView.setVisibility(View.VISIBLE);
    }

    private void hideRecorderView() {
        mViewBinding.recorderView.setVisibility(View.GONE);
    }
}
