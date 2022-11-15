package com.github.aakumykov.yandex_disk_monitor.fragments;

import android.app.Activity;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModelProvider;
import androidx.preference.PreferenceManager;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.github.aakumykov.simple_audio_recorder_module.SimpleAudioRecorder;
import com.github.aakumykov.simple_audio_recorder_module.iSimpleAudioRecorderCallbacks;
import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.basics.BasicFragment;
import com.github.aakumykov.yandex_disk_monitor.databinding.FragmentListBinding;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasCustomTitle;
import com.github.aakumykov.yandex_disk_monitor.interfaces.ItemClickListener;
import com.github.aakumykov.yandex_disk_monitor.interfaces.Navigator;
import com.github.aakumykov.yandex_disk_monitor.interfaces.RecordButtonListener;
import com.github.aakumykov.yandex_disk_monitor.interfaces.ScreenOrientationLocker;
import com.github.aakumykov.yandex_disk_monitor.interfaces.TextMessage;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.other.ScreenPreferences;
import com.github.aakumykov.yandex_disk_monitor.recycler_view.ListAdapter;
import com.github.aakumykov.yandex_disk_monitor.states.list.list_state.BusyListState;
import com.github.aakumykov.yandex_disk_monitor.states.list.list_state.ErrorListState;
import com.github.aakumykov.yandex_disk_monitor.states.list.list_state.ListState;
import com.github.aakumykov.yandex_disk_monitor.utils.EnumUtils;
import com.github.aakumykov.yandex_disk_monitor.utils.ScreenUtils;
import com.github.aakumykov.yandex_disk_monitor.view_model.interaction.InteractionViewModel;
import com.github.aakumykov.yandex_disk_monitor.view_model.list_view_model.ListViewModel;
import com.google.android.material.snackbar.BaseTransientBottomBar;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;

public abstract class ListFragment extends BasicFragment implements
        ItemClickListener, RecordButtonListener, HasCustomTitle, iSimpleAudioRecorderCallbacks {

    private FragmentListBinding mViewBinding;
    private ListViewModel mListViewModel;
    private ListAdapter mAdapter; // TODO: ListAdapter
    private InteractionViewModel mInteractionViewModel;
    private ScreenPreferences mScreenPreferences;

    @Nullable
    private CloudItem mLastItemInList;

    private SimpleAudioRecorder mSimpleAudioRecorder;
    private ScreenOrientationLocker mScreenOrientationLocker;


    @Nullable
    protected CloudItem getLastItem() {
        return mLastItemInList;
    }

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        mViewBinding = FragmentListBinding.inflate(inflater, container, false);

        mListViewModel = new ViewModelProvider(requireActivity(), viewModelsFactory()).get(ListViewModel.class);

        mListViewModel.setNavigator((Navigator) requireActivity());

        mInteractionViewModel = new ViewModelProvider(requireActivity()).get(InteractionViewModel.class);

        mAdapter = new ListAdapter(requireContext(), this, this);
        mViewBinding.recyclerView.setAdapter(mAdapter);

        mScreenPreferences = new ScreenPreferences(
                requireContext().getResources(),
                PreferenceManager.getDefaultSharedPreferences(requireContext()));

        final int colsCount = ScreenUtils.isPortraitMode(requireContext()) ?
                mScreenPreferences.portraitColsCount() : mScreenPreferences.landscapeColsCount();

        RecyclerView.LayoutManager layoutManager = new GridLayoutManager(requireContext(), colsCount);
        mViewBinding.recyclerView.setLayoutManager(layoutManager);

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

        prepareActivityInterfaces();
        prepareRecorder();

        return mViewBinding.getRoot();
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

        mAdapter.setList(cloudItemList);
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



    // Реализация интерфейса ItemClickListener
    @Override
    public void onItemClicked(CloudItem cloudItem) {
        if (cloudItem.hasImage())
            mInteractionViewModel.sendItemClick(cloudItem);
        else
            showToast(R.string.LIST_FRAGMENT_image_not_loaded_yet);
    }

    private void startRecording() {
        if (mSimpleAudioRecorder.isRecordingNow())
            return;

        mScreenOrientationLocker.lockScreenOrientation();
    }

    private void stopRecording() {
        if (!mSimpleAudioRecorder.isRecordingNow())
            return;

        mScreenOrientationLocker.unlockScreenOrientation();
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


    // Другие методы
    private void onRefreshRequested() {
        mListViewModel.refreshList();
    }

    protected abstract void onLoadMoreClicked(View view);



    private void prepareActivityInterfaces() {
        final Activity activity = requireActivity();

        if (activity instanceof ScreenOrientationLocker)
            mScreenOrientationLocker = (ScreenOrientationLocker) activity;
        else
            throw new IllegalStateException("Activity должна реализовывать интерфейс "+ScreenOrientationLocker.class.getSimpleName());
    }

    private void prepareRecorder() {
        mSimpleAudioRecorder = new SimpleAudioRecorder(requireContext(), this);
        getViewLifecycleOwner().getLifecycle().addObserver(mSimpleAudioRecorder);
    }



    // iSimpleAudioRecorderCallbacks
    @Override
    public void onRecordingStarted() {

    }

    @Override
    public void onRecordingFinished(@NonNull String filePath) {

    }

    @Override
    public void onRecordingError(@NonNull String errorMsg) {

    }

    @Override
    public void onAmplitudeChanged(double value) {

    }


    @Override
    public void onRecordButtonPressed(CloudItem cloudItem) {
        showToast("onRecordButtonPressed(), "+cloudItem.name);
    }

    @Override
    public void onRecordButtonReleased(CloudItem cloudItem) {
        showLongToast("onRecordButtonReleased(), "+cloudItem.name);
    }
}
