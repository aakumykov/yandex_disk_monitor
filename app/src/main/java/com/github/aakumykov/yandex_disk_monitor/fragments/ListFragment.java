package com.github.aakumykov.yandex_disk_monitor.fragments;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.work.Data;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkContinuation;
import androidx.work.WorkInfo;
import androidx.work.WorkManager;

import com.github.aakumykov.yandex_disk_monitor.App;
import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.basics.BasicFragment;
import com.github.aakumykov.yandex_disk_monitor.basics.page_view_state.ErrorPageState;
import com.github.aakumykov.yandex_disk_monitor.basics.page_view_state.PageState;
import com.github.aakumykov.yandex_disk_monitor.basics.page_view_state.ProgressPageState;
import com.github.aakumykov.yandex_disk_monitor.cloud_adapters.CloudAdapter;
import com.github.aakumykov.yandex_disk_monitor.cloud_adapters.yandex_disk.YandexDiskCloudAdapter;
import com.github.aakumykov.yandex_disk_monitor.config.CacheConfig;
import com.github.aakumykov.yandex_disk_monitor.databinding.FragmentWithListBinding;
import com.github.aakumykov.yandex_disk_monitor.downloaders.DownloadLinkManager;
import com.github.aakumykov.yandex_disk_monitor.downloaders.ImageDownloadManager;
import com.github.aakumykov.yandex_disk_monitor.downloaders.PreviewDownloadManager;
import com.github.aakumykov.yandex_disk_monitor.downloaders.retrofit_rx_file_downloader.RetrofitRxFileDownloader;
import com.github.aakumykov.yandex_disk_monitor.enums.OpState;
import com.github.aakumykov.yandex_disk_monitor.future_data_module.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.future_data_module.file_repository.ImageFileRepository;
import com.github.aakumykov.yandex_disk_monitor.future_data_module.file_repository.PreviewFileRepository;
import com.github.aakumykov.yandex_disk_monitor.future_data_module.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.future_data_module.room.CloudItemsDAO;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasCustomActions;
import com.github.aakumykov.yandex_disk_monitor.interfaces.ImageDisplayer;
import com.github.aakumykov.yandex_disk_monitor.interfaces.ItemClickListener;
import com.github.aakumykov.yandex_disk_monitor.interfaces.PageTitleManager;
import com.github.aakumykov.yandex_disk_monitor.other.CustomMenuAction;
import com.github.aakumykov.yandex_disk_monitor.other.TextMessage;
import com.github.aakumykov.yandex_disk_monitor.recycler_view.CloudItemAdapter;
import com.github.aakumykov.yandex_disk_monitor.utils.EnumUtils;
import com.github.aakumykov.yandex_disk_monitor.view_model.MainViewModel;
import com.github.aakumykov.yandex_disk_monitor.view_model.MainViewModelFactory;
import com.github.aakumykov.yandex_disk_monitor.workers.check_for_upgates.Constants;
import com.github.aakumykov.yandex_disk_monitor.workers.check_for_upgates.GetExistingItemsCountWorker;
import com.github.aakumykov.yandex_disk_monitor.workers.check_for_upgates.GetNewItemsWorker;
import com.github.aakumykov.yandex_disk_monitor.workers.check_for_upgates.SaveItemsWorker;
import com.yandex.disk.rest.json.Resource;

import java.io.File;
import java.util.List;
import java.util.UUID;

import io.reactivex.disposables.CompositeDisposable;

public class ListFragment extends BasicFragment implements
        HasCustomActions, ItemClickListener {

    private static final String TAG = ListFragment.class.getSimpleName();
    private FragmentWithListBinding mViewBinding;
    private MainViewModel mViewModel;
    private CloudItemAdapter mAdapter; // TODO: ListAdapter
    private PageTitleManager mPageTitleManager; // TODO: PageTitleHandler
    private ImageDisplayer mImageDisplayer; // TODO: ImageDisplayHandler

    private final CompositeDisposable mCompositeDisposable = new CompositeDisposable();

    public static ListFragment create() {
        return new ListFragment();
    }


    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        mViewBinding = FragmentWithListBinding.inflate(inflater, container, false);

        CloudAdapter<Resource> cloudAdapter = new YandexDiskCloudAdapter();

        CloudItemsDAO cloudItemsDAO = App.getAppDatabase().getCloudItemsDAO();
        RetrofitRxFileDownloader rxFileDownloader = RetrofitRxFileDownloader.createDefault();

        File previewDir = new File(requireContext().getCacheDir(), CacheConfig.PREVIEW_DIR_NAME);
        File imagesDir = new File(requireContext().getCacheDir(), CacheConfig.IMAGE_DIR_NAME);

        PreviewFileRepository previewRepo = new PreviewFileRepository(previewDir);
        ImageFileRepository imageFileRepository = new ImageFileRepository(imagesDir);

        CloudItemRepository cloudItemRepository = new CloudItemRepository(cloudItemsDAO);

        PreviewDownloadManager previewDownloadManager = new PreviewDownloadManager(cloudItemRepository, previewRepo, rxFileDownloader);
        DownloadLinkManager downloadLinkManager = new DownloadLinkManager(cloudAdapter, cloudItemRepository);
        ImageDownloadManager imageDownloadManager = new ImageDownloadManager(cloudItemRepository, imageFileRepository, rxFileDownloader);

        MainViewModelFactory factory = new MainViewModelFactory(
                cloudAdapter,
                cloudItemRepository,
                previewDownloadManager,
                downloadLinkManager,
                imageDownloadManager
        );

        mViewModel = new ViewModelProvider(requireActivity(), factory).get(MainViewModel.class);

        mAdapter = new CloudItemAdapter(requireContext(), this);
        mViewBinding.recyclerView.setAdapter(mAdapter);

        RecyclerView.LayoutManager layoutManager = new GridLayoutManager(requireContext(), 2);
        mViewBinding.recyclerView.setLayoutManager(layoutManager);

        DividerItemDecoration hItemDecoration = new DividerItemDecoration(requireContext(),
                DividerItemDecoration.HORIZONTAL);

        DividerItemDecoration vItemDecoration = new DividerItemDecoration(requireContext(),
                DividerItemDecoration.VERTICAL);

        mViewBinding.recyclerView.addItemDecoration(hItemDecoration);
        mViewBinding.recyclerView.addItemDecoration(vItemDecoration);

        mPageTitleManager = (PageTitleManager) requireActivity();
        mImageDisplayer = (ImageDisplayer) requireActivity();

        return mViewBinding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        mViewBinding = null;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        /*if (null == savedInstanceState)
            mViewModel.refreshList();*/
    }

    @Override
    public void onStart() {
        super.onStart();

        mViewModel.getPageState().observe(this, this::onPageStateChanged);
        mViewModel.getListLiveData().observe(this, this::onListChanged);
        mViewModel.getMessageEvent().observe(this, this::onNewMessageEvent);
    }


    private void onPageStateChanged(PageState pageState) {
        switch (pageState.mode) {
            case IDLE:
                setIdlePageState();
                break;
            case PROGRESS:
                setProgressPageState((ProgressPageState) pageState);
                break;
            case ERROR:
                setErrorPageState((ErrorPageState) pageState);
                break;
            default:
                EnumUtils.throwUnknownValue(pageState.mode);
        }
    }

    private void onListChanged(List<CloudItem> cloudItemList) {
        mAdapter.setList(cloudItemList);
        mPageTitleManager.setPageTitle("Элементов: "+cloudItemList.size());
    }

    private void onNewMessageEvent(TextMessage textMessage) {
        toast(textMessage.get(requireContext()));
    }


    private void setIdlePageState() {
        hideView(mViewBinding.progressMessage);
        hideView(mViewBinding.progressBar);
        hideView(mViewBinding.errorView);
    }

    private void setProgressPageState(ProgressPageState progressPageState) {
        showView(mViewBinding.progressBar);
        hideView(mViewBinding.errorView);

        mViewBinding.progressMessage.setText(progressPageState.getMessage(requireContext()));
        showView(mViewBinding.progressMessage);
    }

    private void setErrorPageState(ErrorPageState errorPageState) {
        hideView(mViewBinding.progressBar);
        hideView(mViewBinding.progressMessage);

        mViewBinding.errorView.setText(errorPageState.getMessage());
        showView(mViewBinding.errorView);
    }

    private void showView(View view) {
        view.setVisibility(View.VISIBLE);
    }

    private void hideView(View view) {
        view.setVisibility(View.GONE);
    }

    // TODO: отделить действия, вызываемые из MainActivity с помощью интерфейса

    @Override
    public CustomMenuAction[] getCustomActions() {

        return new CustomMenuAction[] {
                new CustomMenuAction(
                        R.drawable.ic_load_list,
                        R.string.MENU_ITEM_load_list,
                        () -> mViewModel.loadInitialList()
                )
                , new CustomMenuAction(
                        R.drawable.ic_refresh,
                        R.string.MENU_ITEM_refresh,
                        () -> {
//                            mViewModel.refreshList();
                            refreshListViaWorkManager();
                        }
                )
                , new CustomMenuAction(
                        R.drawable.ic_delete,
                        R.string.MENU_ITEM_clear_db,
                        () -> mViewModel.clearDB()
                )
        };
    }

    private void refreshListViaWorkManager() {

        final OneTimeWorkRequest getItemsCount = new OneTimeWorkRequest.Builder(GetExistingItemsCountWorker.class)
                .addTag(GetExistingItemsCountWorker.TAG)
                .build();

        final OneTimeWorkRequest getNewItems = new OneTimeWorkRequest.Builder(GetNewItemsWorker.class)
                .addTag(GetNewItemsWorker.TAG)
                .build();

        final OneTimeWorkRequest saveItems = new OneTimeWorkRequest.Builder(SaveItemsWorker.class)
                .addTag(SaveItemsWorker.TAG)
                .build();

        final UUID getCountWorkId = getNewItems.getId();
        final UUID getItemsWorkId = getNewItems.getId();
        final UUID saveItemsWorkerId = saveItems.getId();

        final WorkManager workManager = WorkManager.getInstance(requireContext());

        WorkContinuation workContinuation = workManager
                .beginWith(getItemsCount)
                .then(getNewItems)
                .then(saveItems);

        workManager.getWorkInfoByIdLiveData(getItemsWorkId)
                .observe(this, this::onNewWorkInfo);

        workContinuation.enqueue();
    }

    private void onNewWorkInfo(WorkInfo workInfo) {

        Log.d(TAG, "workInfo: "+workInfo);

        final Data progressData = workInfo.getProgress();

        @Nullable final String opStateName = progressData.getString(Constants.KEY_OPERATION_STATE);
        if (null == opStateName)
            return;

        final OpState opState = OpState.valueOf(opStateName);

        switch (opState) {
            case BUSY:
                setProgressPageState(new ProgressPageState(R.string.checking_for_new_items));
                break;
            case IDLE:
            case SUCCESS:
                setIdlePageState();
                break;
            case ERROR:
                // TODO: всплывающее сообщение
                setErrorPageState(new ErrorPageState(new Exception("Ошибка проверки обновлений")));
                break;
            default:
                EnumUtils.throwUnknownValue(opState);
        }
    }


    @Override
    public void onItemClicked(CloudItem cloudItem) {
        if (cloudItem.hasImage())
            mImageDisplayer.displayImage(cloudItem);
        else
            toast(R.string.LIST_FRAGMENT_image_not_loaded_yet);
    }

    @Override
    public void onItemStateClicked(CloudItem cloudItem) {

        /*if (cloudItem.hasError()) {

            String errorMessage = cloudItem.errorMessage;

            if (null == errorMessage)
                errorMessage = getString(R.string.CLOUD_ITEM_unknown_error);

            Snackbar.make(mViewBinding.getRoot(), errorMessage, BaseTransientBottomBar.LENGTH_LONG)
                    .show();
        }*/
    }
}
