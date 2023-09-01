package com.github.aakumykov.yandex_disk_monitor.fragments.cc_fragments_in_tabs;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.lifecycle.LiveData;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.RecyclerView;

import com.github.aakumykov.yandex_disk_monitor.App;
import com.github.aakumykov.yandex_disk_monitor.DisplayFreezeController;
import com.github.aakumykov.yandex_disk_monitor.ItemInputEvent;
import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.RecordingEvent;
import com.github.aakumykov.yandex_disk_monitor.basics.BasicFragment;
import com.github.aakumykov.yandex_disk_monitor.databinding.FragmentGridViewBinding;
import com.github.aakumykov.yandex_disk_monitor.grid_view.adapter.ItemsGridAdapter;
import com.github.aakumykov.yandex_disk_monitor.grid_view.layout_manager.StoppableGridLayoutManager;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasCustomTitle;
import com.github.aakumykov.yandex_disk_monitor.interfaces.SwipeRefreshView;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.other.LongClickUpDownTouchListener;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.states.list.list_state.ErrorListState;
import com.github.aakumykov.yandex_disk_monitor.states.list.list_state.ListState;
import com.github.aakumykov.yandex_disk_monitor.utils.DaggerViewModelsHelper;
import com.github.aakumykov.yandex_disk_monitor.utils.EnumUtils;
import com.github.aakumykov.yandex_disk_monitor.view_models.ItemsGridViewModel;
import com.github.aakumykov.yandex_disk_monitor.view_models.global_actions.GlobalAction;
import com.github.aakumykov.yandex_disk_monitor.view_models.global_actions.GlobalActionsViewModel;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import java.util.List;

public abstract class ItemsGridFragment extends BasicFragment
        implements HasCustomTitle,
        SwipeRefreshView,
        LongClickUpDownTouchListener.Callbacks<CloudItem>
{
    private static final String TAG = ItemsGridFragment.class.getSimpleName();

    // ViewBinding
    private FragmentGridViewBinding mBinding;

    // Компоненты RecyclerView
    private ItemsGridAdapter mItemsGridAdapter;
    private StoppableGridLayoutManager mStoppableGridLayoutManager;

    // ViewModel
    protected ItemsGridViewModel mItemsGridViewModel;
    private GlobalActionsViewModel mGlobalActionsViewModel;

    // Делегаты View
    private DisplayFreezeController mDisplayFreezeController;

    // EventBus
    private final EventBus mEventBus = App.getAppComponentStatic().getEventBus();

    // Контроллеры фоновой загрузки частей "элементов списка"
//    private PreviewLoadingController mPreviewLoadingController;
//    private DownloadLinkLoadingController mDownloadLinkLoadingController;


    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        prepareLayout(inflater, container);
        prepareViewModels();
        prepareRecyclerView();
        prepareDisplayFreezeController();
//        prepareBackgroundLoadingControllers();

        return mBinding.getRoot();
    }

    @Override
    public void onStart() {
        super.onStart();
        mDisplayFreezeController.attach(this, mStoppableGridLayoutManager);
        mEventBus.register(this);
    }

    @Override
    public void onStop() {
        super.onStop();
        mDisplayFreezeController.detach();
        mEventBus.unregister(this);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        mBinding = null;
        mStoppableGridLayoutManager = null;
        mItemsGridAdapter = null;
    }

    @Override
    public abstract String getTitle();


    @Subscribe(sticky = true)
    public void onRecordingStarted(RecordingEvent.Started started) {
        mDisplayFreezeController.freezeView();
    }

    @Subscribe(sticky = true)
    public void onRecordingStopped(RecordingEvent.Stopped stopped) {
        mDisplayFreezeController.unfreezeView();
    }


    private void prepareLayout(@NonNull LayoutInflater inflater, @Nullable ViewGroup container) {
        mBinding = FragmentGridViewBinding.inflate(inflater, container, false);
        mBinding.swipeRefreshLayout.setOnRefreshListener(() -> onSwipeRefreshRequested());
    }

    private void prepareViewModels() {
        mItemsGridViewModel = DaggerViewModelsHelper.get(this, ItemsGridViewModel.class);

        // FIXME: анонимный класс Наблюдателя
        getItemsListLiveData().observe(getViewLifecycleOwner(), this::onListChanged);
        mItemsGridViewModel.getListState().observe(getViewLifecycleOwner(), this::onListStateChanged);

        mGlobalActionsViewModel = DaggerViewModelsHelper.get(requireActivity(), GlobalActionsViewModel.class);
        mGlobalActionsViewModel.getGlobalActions().observe(getViewLifecycleOwner(), this::onGlobalActionRequested);

        getViewLifecycleOwner().getLifecycle().addObserver(mItemsGridViewModel);
    }

    protected abstract LiveData<List<CloudItem>> getItemsListLiveData();

    private void prepareRecyclerView() {

        mItemsGridAdapter = new ItemsGridAdapter(requireContext(), this);
        mItemsGridAdapter.setStateRestorationPolicy(RecyclerView.Adapter.StateRestorationPolicy.PREVENT_WHEN_EMPTY);

        mBinding.recyclerView.setAdapter(mItemsGridAdapter);

        mBinding.recyclerView.addItemDecoration(new DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL));
        mBinding.recyclerView.addItemDecoration(new DividerItemDecoration(requireContext(), DividerItemDecoration.HORIZONTAL));

        mStoppableGridLayoutManager = new StoppableGridLayoutManager(requireContext(), 2);
        mBinding.recyclerView.setLayoutManager(mStoppableGridLayoutManager);
    }

    private void prepareDisplayFreezeController() {
        mDisplayFreezeController = new DisplayFreezeController();
    }

    private void prepareBackgroundLoadingControllers() {
        final CloudItemRepository cloudItemRepository = App.getAppComponentStatic().getCloudItemRepository();

//        final PreviewDownloadStarter previewDownloadStarter = App.getAppComponentStatic().getPreviewDownloadingStarter();
//        mPreviewLoadingController = new PreviewLoadingController(this, previewDownloadStarter, cloudItemRepository);
//        mPreviewLoadingController.start();


//        final DownloadLinkLoadingStarter downloadLinkLoadingStarter = App.getAppComponentStatic().getDownloadLinkLoadingStarter();
//        mDownloadLinkLoadingController = new DownloadLinkLoadingController(this, cloudItemRepository, downloadLinkLoadingStarter);
//        mDownloadLinkLoadingController.start();
    }


    private void onListChanged(List<CloudItem> cloudItemList) {
        mItemsGridAdapter.setList(cloudItemList);
    }

    private void onListStateChanged(ListState listState) {

        switch (listState.mode) {
            case IDLE:
                hideError();
                setRefreshing(false);
                break;

            case PROGRESS:
                hideError();
                setRefreshing(true);
                break;

            case ERROR:
                setRefreshing(false);

                final ErrorListState errorListState = (ErrorListState) listState;

                showError(getString(R.string.ERROR_refreshing_list, errorListState.getMessage()));

                /*showErrorSnackbar(mBinding.getRoot(),
                        errorListState.getMessage(),
                        getString(R.string.SNACKBAR_action_retry),
                        () -> mGlobalActionsViewModel.sendGlobalAction(GlobalAction.REFRESH));*/
                break;

            default:
                EnumUtils.throwUnknownValue(listState.mode);
        }
    }


    private void onGlobalActionRequested(GlobalAction globalAction) {
        switch (globalAction) {
            case REFRESH:
                mItemsGridViewModel.refreshList();
                break;
            case LOAD_MORE:
                mItemsGridViewModel.loadMoreItemsFromBottom();
                break;
            default:
                EnumUtils.throwUnknownValue(globalAction);
        }
    }


    private void onSwipeRefreshRequested() {
        mItemsGridViewModel.refreshList();
    }


    // LongClickUpDownTouchListener.Callbacks
    @Override
    public void onTouchedDown(CloudItem cloudItem) {
        mEventBus.post(new ItemInputEvent.TouchDown(cloudItem));
    }

    @Override
    public void onTouchedUp(CloudItem cloudItem) {
        mEventBus.post(new ItemInputEvent.TouchUp(cloudItem));
    }

    @Override
    public void onTouchClicked(CloudItem cloudItem) {
        mEventBus.post(new ItemInputEvent.Click(cloudItem));
    }

    @Override
    public void onTouchLongClicked(CloudItem cloudItem) {
        mEventBus.post(new ItemInputEvent.LongClick(cloudItem));
    }


    // SwipeRefreshView
    @Override
    public void enableSwipeRefresh() {
        mBinding.swipeRefreshLayout.setEnabled(true);
    }

    @Override
    public void disableSwipeRefresh() {
        mBinding.swipeRefreshLayout.setEnabled(false);
    }

    @Override
    public void setRefreshing(boolean isActive) {
        mBinding.swipeRefreshLayout.setRefreshing(isActive);
    }


    protected void showError(@StringRes int errorMsgId) {
        showError(getString(errorMsgId));
    }

    protected void showError(String errorMsg) {
        mBinding.errorViewInclude.errorMessageView.setText(errorMsg);
        mBinding.errorViewInclude.errorMessageView.setVisibility(View.VISIBLE);
    }

    protected void hideError() {
        mBinding.errorViewInclude.errorMessageView.setText("");
        mBinding.errorViewInclude.errorMessageView.setVisibility(View.GONE);
    }
}
