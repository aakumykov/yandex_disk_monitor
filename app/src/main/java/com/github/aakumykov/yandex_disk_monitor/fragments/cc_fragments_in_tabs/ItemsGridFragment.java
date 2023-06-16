package com.github.aakumykov.yandex_disk_monitor.fragments.cc_fragments_in_tabs;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.DividerItemDecoration;

import com.github.aakumykov.yandex_disk_monitor.App;
import com.github.aakumykov.yandex_disk_monitor.DisplayFreezeController;
import com.github.aakumykov.yandex_disk_monitor.ItemInputEvent;
import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.RecordingEvent;
import com.github.aakumykov.yandex_disk_monitor.basics.BasicFragment;
import com.github.aakumykov.yandex_disk_monitor.databinding.FragmentItemsGridBinding;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasCustomActions;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasCustomTitle;
import com.github.aakumykov.yandex_disk_monitor.interfaces.SwipeRefreshView;
import com.github.aakumykov.yandex_disk_monitor.items_grid_recycler_view.adapter.ItemsGridAdapter;
import com.github.aakumykov.yandex_disk_monitor.items_grid_recycler_view.layout_manager.StoppableGridLayoutManager;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.other.CustomMenuAction;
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

public class ItemsGridFragment extends BasicFragment
        implements HasCustomTitle, HasCustomActions,
        SwipeRefreshView,
        LongClickUpDownTouchListener.Callbacks<CloudItem>
{
    private static final String TAG = ItemsGridFragment.class.getSimpleName();

    // ViewBinding
    private FragmentItemsGridBinding mBinding;

    // Компоненты RecyclerView
    private ItemsGridAdapter mItemsGridAdapter;
    private StoppableGridLayoutManager mStoppableGridLayoutManager;

    // ViewModel
    private ItemsGridViewModel mItemsGridViewModel;

    // Делегаты View
    private DisplayFreezeController mDisplayFreezeController;

    // EventBus
    private final EventBus mEventBus = App.getAppComponentStatic().getEventBus();

    private GlobalActionsViewModel mGlobalActionsViewModel;

    // Контроллеры фоновой загрузки частей "элементов списка"
//    private PreviewLoadingController mPreviewLoadingController;
//    private DownloadLinkLoadingController mDownloadLinkLoadingController;


    public static ItemsGridFragment create() {
        return new ItemsGridFragment();
    }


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


    @Override
    public CustomMenuAction[] getCustomActions() {
        return new CustomMenuAction[] {
                new CustomMenuAction(
                        R.id.actionPreferences,
                        R.drawable.ic_preferences,
                        R.string.MENU_ITEM_preferences,
                        false,
                        () -> showToast(R.string.not_implemented_yet)
                ),
                new CustomMenuAction(
                        R.id.actionAuthorization,
                        R.drawable.ic_login,
                        R.string.MENU_ITEM_login,
                        true,
                        () -> {}
                )
        };
    }


    private void prepareLayout(@NonNull LayoutInflater inflater, @Nullable ViewGroup container) {
        mBinding = FragmentItemsGridBinding.inflate(inflater, container, false);
        mBinding.swipeRefreshLayout.setOnRefreshListener(() -> onSwipeRefreshRequested());
        mBinding.loadMoreButton.setOnClickListener(v -> onLoadMoreClicked());
    }

    private void prepareViewModels() {
        mItemsGridViewModel = DaggerViewModelsHelper.get(this, ItemsGridViewModel.class);
        mItemsGridViewModel.getList().observe(getViewLifecycleOwner(), this::onListChanged);
        mItemsGridViewModel.getListState().observe(getViewLifecycleOwner(), this::onListStateChanged);

        mGlobalActionsViewModel = DaggerViewModelsHelper.get(requireActivity(), GlobalActionsViewModel.class);
        mGlobalActionsViewModel.getGlobalActions().observe(getViewLifecycleOwner(), this::onGlobalActionRequested);
    }

    private void prepareRecyclerView() {

        mItemsGridAdapter = new ItemsGridAdapter(requireContext(), this);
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
                setRefreshing(false);
                break;

            case PROGRESS:
                setRefreshing(true);
                break;

            case ERROR:
                setRefreshing(false);

                final ErrorListState errorListState = (ErrorListState) listState;
                showErrorSnackbar(mBinding.getRoot(),
                        errorListState.getMessage(),
                        getString(R.string.SNACKBAR_action_retry),
                        () -> mGlobalActionsViewModel.sendGlobalAction(GlobalAction.REFRESH));
                break;

            default:
                EnumUtils.throwUnknownValue(listState.mode);
        }
    }


    private void onGlobalActionRequested(GlobalAction globalAction) {
        if (globalAction == GlobalAction.REFRESH) {
            mItemsGridViewModel.refreshList();
        } else {
            EnumUtils.throwUnknownValue(globalAction);
        }
    }


    private void onSwipeRefreshRequested() {
        mItemsGridViewModel.refreshList();
    }

    private void onLoadMoreClicked() {
        mItemsGridViewModel.loadMoreItemsFromBottom();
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
}
