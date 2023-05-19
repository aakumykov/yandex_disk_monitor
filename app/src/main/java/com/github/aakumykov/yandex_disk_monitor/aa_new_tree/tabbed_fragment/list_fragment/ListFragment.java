package com.github.aakumykov.yandex_disk_monitor.aa_new_tree.tabbed_fragment.list_fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.DividerItemDecoration;

import com.github.aakumykov.yandex_disk_monitor.App;
import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.aa_new_tree.tabbed_fragment.list_fragment.recycler_view.adapter.GridAdapter;
import com.github.aakumykov.yandex_disk_monitor.aa_new_tree.tabbed_fragment.list_fragment.recycler_view.layout_manager.StoppableGridLayoutManager;
import com.github.aakumykov.yandex_disk_monitor.aa_new_tree.tabbed_fragment.list_fragment.view_model.ListViewModel2;
import com.github.aakumykov.yandex_disk_monitor.basics.BasicFragment;
import com.github.aakumykov.yandex_disk_monitor.databinding.FragmentList2Binding;
import com.github.aakumykov.yandex_disk_monitor.download_controllers.DownloadLinkLoadingController;
import com.github.aakumykov.yandex_disk_monitor.events.ItemInputEvent;
import com.github.aakumykov.yandex_disk_monitor.events.RecordingEvent;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasCustomActions;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasCustomTitle;
import com.github.aakumykov.yandex_disk_monitor.interfaces.Navigator;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.other.CustomMenuAction;
import com.github.aakumykov.yandex_disk_monitor.other.LongClickUpDownTouchListener;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.utils.DaggerViewModelsHelper;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import java.util.List;

public class ListFragment extends BasicFragment
        implements HasCustomTitle, HasCustomActions,
        LongClickUpDownTouchListener.Callbacks<CloudItem>
{
    private static final String TAG = ListFragment.class.getSimpleName();

    // ViewBinding
    private FragmentList2Binding mBinding;

    // Компоненты RecyclerView
    private GridAdapter mListAdapter;
    private StoppableGridLayoutManager mStoppableGridLayoutManager;

    // ViewModel
    private ListViewModel2 mListViewModel2;

    // Делегаты View
    private DisplayFreezeController mDisplayFreezeController;

    // EventBus
    private final EventBus mEventBus = App.getAppComponentStatic().getEventBus();

    // Контроллеры фоновой загрузки частей "элементов списка"
//    private PreviewLoadingController mPreviewLoadingController;
    private DownloadLinkLoadingController mDownloadLinkLoadingController;


    public static ListFragment create() {
        return new ListFragment();
    }


    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        mBinding = FragmentList2Binding.inflate(inflater, container, false);

        prepareViewModels();
        prepareRecyclerView();
        prepareViewControllers();
        prepareBackgroundLoadingControllers();

        return mBinding.getRoot();
    }

    @Override
    public void onStart() {
        super.onStart();
        mDisplayFreezeController.attach(mBinding, mStoppableGridLayoutManager);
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
        mListAdapter = null;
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
                        () -> ((Navigator) requireActivity()).goToPreferences()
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


    private void prepareViewModels() {
        mListViewModel2 = DaggerViewModelsHelper.get(this, ListViewModel2.class);
        mListViewModel2.getList().observe(getViewLifecycleOwner(), this::onListChanged);
    }

    private void prepareRecyclerView() {

        mListAdapter = new GridAdapter(requireContext(), this);
        mBinding.recyclerView.setAdapter(mListAdapter);

        mBinding.recyclerView.addItemDecoration(new DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL));
        mBinding.recyclerView.addItemDecoration(new DividerItemDecoration(requireContext(), DividerItemDecoration.HORIZONTAL));

        mStoppableGridLayoutManager = new StoppableGridLayoutManager(requireContext(), 2);
        mBinding.recyclerView.setLayoutManager(mStoppableGridLayoutManager);
    }

    private void prepareViewControllers() {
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
        mListAdapter.setList(cloudItemList);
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
}
