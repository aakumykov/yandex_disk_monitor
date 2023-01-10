package com.github.aakumykov.yandex_disk_monitor.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.RecyclerView;

import com.github.aakumykov.yandex_disk_monitor.App;
import com.github.aakumykov.yandex_disk_monitor.DisplayFreezeController;
import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.RecorderViewController;
import com.github.aakumykov.yandex_disk_monitor.activities.main_activity2.view_controllers.InteractionsDisplayController;
import com.github.aakumykov.yandex_disk_monitor.audio_comment_recorder.RecorderEvent2;
import com.github.aakumykov.yandex_disk_monitor.audio_comment_recorder.comment_recorder.CommentRecorder2;
import com.github.aakumykov.yandex_disk_monitor.basics.BasicFragment;
import com.github.aakumykov.yandex_disk_monitor.databinding.FragmentList2Binding;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasCustomTitle;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.other.CustomTouchListener;
import com.github.aakumykov.yandex_disk_monitor.recycler_view.CustomGridLayoutManager;
import com.github.aakumykov.yandex_disk_monitor.recycler_view.ItemTouchCallback;
import com.github.aakumykov.yandex_disk_monitor.recycler_view.ListAdapter2;
import com.github.aakumykov.yandex_disk_monitor.utils.DaggerViewModelsHelper;
import com.github.aakumykov.yandex_disk_monitor.utils.EnumUtils;
import com.github.aakumykov.yandex_disk_monitor.view_models.ListViewModel2;
import com.github.aakumykov.yandex_disk_monitor.view_models.interaction.ItemInteractionViewModel;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import java.util.List;

public class ListFragment2 extends BasicFragment implements HasCustomTitle {

    private static final String TAG = ListFragment2.class.getSimpleName();

    // ViewBinding
    private FragmentList2Binding mBinding;

    // Компоненты RecyclerView
    private ListAdapter2 mListAdapter;
    private CustomGridLayoutManager mLayoutManager;

    // ViewModel
    private ItemInteractionViewModel mItemInteractionViewModel;

    // Классы, инкапсулирующие операции над View
    private ListStateProcessor mListStateProcessor;
    private DisplayFreezeController mDisplayFreezeController;
    private RecorderViewController mRecorderViewController;
    private ListViewModel2 mListViewModel2;

    // Временное
    private InteractionsDisplayController mInteractionsDisplayController;

    // CustomTouchListener
    private CustomTouchListener mCustomTouchListener;

    // CommentRecorder
    private CommentRecorder2 mCommentRecorder;


    private final ItemTouchCallback mItemTouchCallback = new ItemTouchCallback() {
        @Override
        public void onItemTouchedDown(CloudItem cloudItem) {
            mItemInteractionViewModel.onItemTouchedDown(cloudItem);
        }

        @Override
        public void onItemTouchMove(CloudItem cloudItem) {
            mItemInteractionViewModel.onItemTouchMove(cloudItem);
        }

        @Override
        public void onItemTouchedUp(CloudItem cloudItem) {
            mItemInteractionViewModel.onItemTouchedUp(cloudItem);
        }
    };


    public static ListFragment2 create() {
        return new ListFragment2();
    }


    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        mBinding = FragmentList2Binding.inflate(inflater, container, false);

        prepareListViewModel();
        prepareItemInteractionViewModel();
        prepareRecyclerView();
        prepareViewControllers();
        prepareCommentRecorder();

        return mBinding.getRoot();
    }

    @Override
    public void onStart() {
        super.onStart();
        EventBus.getDefault().register(this);
    }

    @Override
    public void onStop() {
        super.onStop();
        EventBus.getDefault().unregister(this);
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


    @Subscribe
    public void onRecordingStarted(RecorderEvent2.Started startedEvent) {
        mRecorderViewController.showRecorderView();
    }

    @Subscribe
    public void onRecordingFinished(RecorderEvent2.Finished finishedEvent) {
        mRecorderViewController.hideRecorderView();
    }


    private void prepareListViewModel() {
//        ListViewModel listViewModel = DaggerViewModelsHelper.get(this, ListViewModel.class);
//        listViewModel.getListStateLiveData().observe(getViewLifecycleOwner(), listState -> mListStateProcessor.onListStateChanged(listState));
//        listViewModel.getAllItemsLiveData().observe(getViewLifecycleOwner(), this::onListChanged);

        mListViewModel2 = DaggerViewModelsHelper.get(this, ListViewModel2.class);
        mListViewModel2.getList().observe(getViewLifecycleOwner(), this::onListChanged);
    }

    private void prepareItemInteractionViewModel() {
        mItemInteractionViewModel = DaggerViewModelsHelper.get(requireActivity(), ItemInteractionViewModel.class);
        mItemInteractionViewModel.getItemClickEvents().observe(requireActivity(), this::onItemClicked);
        mItemInteractionViewModel.getItemLongClickEvents().observe(getViewLifecycleOwner(), this::onItemLongClicked);
        mItemInteractionViewModel.getItemTouchEvents().observe(getViewLifecycleOwner(), itemTouchEvent -> mInteractionsDisplayController.onItemTouchEvent(itemTouchEvent));
        mItemInteractionViewModel.getItemTouchUpEvents().observe(getViewLifecycleOwner(), this::onItemTouchedUp);
    }

    private void prepareViewControllers() {
        mListStateProcessor = new ListStateProcessor(mBinding);
        mInteractionsDisplayController = new InteractionsDisplayController(mBinding);
        mDisplayFreezeController = new DisplayFreezeController(mBinding, mLayoutManager);
        mRecorderViewController = new RecorderViewController(mBinding);
    }

    private void prepareCommentRecorder() {

        mCommentRecorder = new CommentRecorder2(
                App.getAppComponentStatic().getSoundLocalDataSource(),
                App.getAppComponentStatic().getSoundRemoteDataSource(),
                App.getAppComponentStatic().getAudioRecorder()
        );
    }

    private void prepareRecyclerView() {

        mListAdapter = new ListAdapter2(mItemInteractionViewModel, mItemTouchCallback);
        mBinding.recyclerView.setAdapter(mListAdapter);

        mBinding.recyclerView.addItemDecoration(new DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL));
        mBinding.recyclerView.addItemDecoration(new DividerItemDecoration(requireContext(), DividerItemDecoration.HORIZONTAL));

        mLayoutManager = new CustomGridLayoutManager(requireContext(), 2);
        mBinding.recyclerView.setLayoutManager(mLayoutManager);

        mBinding.recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);

                ListAdapter2 listAdapter2 = (ListAdapter2) recyclerView.getAdapter();

            if (RecyclerView.SCROLL_STATE_IDLE != newState)
                    mCustomTouchListener.onParentViewScrolling();
            }
        });
    }


    private void onListChanged(List<CloudItem> cloudItemList) {
        mListAdapter.setList(cloudItemList);
    }


    private void onItemClicked(CloudItem cloudItem) {

    }

    private void onItemLongClicked(CloudItem cloudItem) {
        mDisplayFreezeController.freezeView();
         mInteractionsDisplayController.showLongClick();
        mCommentRecorder.startRecordingComment(cloudItem);
    }

    private void onItemTouchedUp(CloudItem cloudItem) {
        mCommentRecorder.finishRecordingComment();
        mDisplayFreezeController.unfreezeView();
    }


    private void onNewRecorderEvent(RecorderEvent2 event2) {
        switch (event2.mode) {
            case RECORDING_STARTED:
                mRecorderViewController.showRecorderView();
                break;
            case RECORDING_FINISHED:
                mRecorderViewController.hideRecorderView();
                break;
            case RECORDING_ERROR:
                final String errorMsg = getString(R.string.recording_error, ((RecorderEvent2.Error) event2).getError());
                showToast(errorMsg);
                break;
            default:
                EnumUtils.throwUnknownValue(event2.mode);
        }
    }
}
