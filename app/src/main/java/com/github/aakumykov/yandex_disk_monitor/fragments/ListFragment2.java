package com.github.aakumykov.yandex_disk_monitor.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.RecyclerView;

import com.github.aakumykov.yandex_disk_monitor.DisplayFreezeController;
import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.activities.main_activity2.view_controllers.InteractionsDisplayController;
import com.github.aakumykov.yandex_disk_monitor.audio_comment_recorder.recording_events.RecordingEvent;
import com.github.aakumykov.yandex_disk_monitor.basics.BasicFragment;
import com.github.aakumykov.yandex_disk_monitor.databinding.FragmentList2Binding;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasCustomTitle;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.other.LongClickUpDownTouchListener;
import com.github.aakumykov.yandex_disk_monitor.recycler_view.ListAdapter2;
import com.github.aakumykov.yandex_disk_monitor.recycler_view.StoppableGridLayoutManager;
import com.github.aakumykov.yandex_disk_monitor.utils.DaggerViewModelsHelper;
import com.github.aakumykov.yandex_disk_monitor.view_models.ListViewModel2;
import com.github.aakumykov.yandex_disk_monitor.view_models.interaction.ItemInteractionViewModel;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import java.util.List;

public class ListFragment2 extends BasicFragment
        implements HasCustomTitle, LongClickUpDownTouchListener.Callbacks<CloudItem>
{
    private static final String TAG = ListFragment2.class.getSimpleName();

    // ViewBinding
    private FragmentList2Binding mBinding;

    // Компоненты RecyclerView
    private RecyclerView mRecyclerView;
    private ListAdapter2 mListAdapter;
    private StoppableGridLayoutManager mStoppableGridLayoutManager;

    // ViewModel
    private ListViewModel2 mListViewModel2;
    private ItemInteractionViewModel mItemInteractionViewModel;

    // Делегаты View
    private DisplayFreezeController mDisplayFreezeController;
    // TODO: отключить
    private InteractionsDisplayController mInteractionsDisplayController;

    // EventBus
    private final EventBus mEventBus = EventBus.getDefault();


    public static ListFragment2 create() {
        return new ListFragment2();
    }


    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        mBinding = FragmentList2Binding.inflate(inflater, container, false);
        mRecyclerView = mBinding.recyclerView;

        prepareViewModels();
        prepareRecyclerView();
        prepareViewControllers();

        return mBinding.getRoot();
    }

    @Override
    public void onStart() {
        super.onStart();
        mEventBus.register(this);
    }

    @Override
    public void onStop() {
        super.onStop();
        mEventBus.unregister(this);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        mBinding = null;
    }

    @Override
    public String getTitle() {
        return getString(R.string.ALL_ITEMS_FRAGMENT_page_title);
    }


    @Subscribe(sticky = true)
    public void onRecordingStarted(RecordingEvent.Started started) {
        mDisplayFreezeController.freezeView();
    }

    @Subscribe(sticky = true)
    public void onRecordingStopped(RecordingEvent.Stopped stopped) {
        mDisplayFreezeController.unfreezeView();
    }



    private void prepareViewModels() {
        mListViewModel2 = DaggerViewModelsHelper.get(this, ListViewModel2.class);
        mListViewModel2.getList().observe(getViewLifecycleOwner(), this::onListChanged);

        mItemInteractionViewModel = DaggerViewModelsHelper.get(requireActivity(), ItemInteractionViewModel.class);
    }

    private void prepareRecyclerView() {

        mListAdapter = new ListAdapter2(requireContext(), this);
        mRecyclerView.setAdapter(mListAdapter);

        mRecyclerView.addItemDecoration(new DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL));
        mRecyclerView.addItemDecoration(new DividerItemDecoration(requireContext(), DividerItemDecoration.HORIZONTAL));

        mStoppableGridLayoutManager = new StoppableGridLayoutManager(requireContext(), 2);
        mRecyclerView.setLayoutManager(mStoppableGridLayoutManager);
    }

    private void prepareViewControllers() {
        mInteractionsDisplayController = new InteractionsDisplayController(mBinding);
        mDisplayFreezeController = new DisplayFreezeController(mBinding, mStoppableGridLayoutManager);
    }


    private void onListChanged(List<CloudItem> cloudItemList) {
        mListAdapter.setList(cloudItemList);
    }


    // LongClickUpDownTouchListener.Callbacks
    @Override
    public void onTouchedDown(CloudItem payload) {
        mInteractionsDisplayController.showDown();
    }

    @Override
    public void onClicked(CloudItem payload) {
        mInteractionsDisplayController.showClick();
    }

    @Override
    public void onLongClicked(CloudItem cloudItem) {
        mInteractionsDisplayController.showLongClick();
//        mDisplayFreezeController.freezeView();
        mEventBus.postSticky(new RecordingEvent.Started(cloudItem));
    }

    @Override
    public void onTouchedUp(CloudItem cloudItem) {
        mInteractionsDisplayController.showUp();
//        mDisplayFreezeController.unfreezeView();
        mEventBus.postSticky(new RecordingEvent.Stopped(cloudItem));
    }
}
