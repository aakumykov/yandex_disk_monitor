package com.github.aakumykov.yandex_disk_monitor.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.PagerSnapHelper;
import androidx.recyclerview.widget.RecyclerView;

import com.github.aakumykov.yandex_disk_monitor.App;
import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.basics.BasicFragment;
import com.github.aakumykov.yandex_disk_monitor.databinding.FragmentImageView2Binding;
import com.github.aakumykov.yandex_disk_monitor.dual_page_exo_player.DualPageExoPlayer;
import com.github.aakumykov.yandex_disk_monitor.enums.OpState;
import com.github.aakumykov.yandex_disk_monitor.item_view.ItemViewHolderFactory;
import com.github.aakumykov.yandex_disk_monitor.item_view.ViewHolderCallback;
import com.github.aakumykov.yandex_disk_monitor.item_view.ViewHolderCommand;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders.ContentReadyViewHolder;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders.ItemViewHolder;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.page_content_processor.ImagePageProcessor;
import com.github.aakumykov.yandex_disk_monitor.page_content_processor.PageContentProcessorHelper;
import com.github.aakumykov.yandex_disk_monitor.page_content_processor.VideoPageProcessor;
import com.github.aakumykov.yandex_disk_monitor.pager_recyclerview.ItemClickCallback;
import com.github.aakumykov.yandex_disk_monitor.pager_recyclerview.PagerListAdapter;
import com.github.aakumykov.yandex_disk_monitor.pager_recyclerview.PagerRecyclerView;
import com.github.aakumykov.yandex_disk_monitor.pager_recyclerview.RecyclerViewPreScrollHelper;
import com.github.aakumykov.yandex_disk_monitor.pager_recyclerview.item_view_type_detector.ItemViewTypeDetectorFactory;
import com.github.aakumykov.yandex_disk_monitor.utils.BundleHelper;
import com.github.aakumykov.yandex_disk_monitor.utils.DaggerViewModelsHelper;
import com.github.aakumykov.yandex_disk_monitor.utils.EnumUtils;
import com.github.aakumykov.yandex_disk_monitor.view_models.image_view.ImageViewViewModel;
import com.github.aakumykov.yandex_disk_monitor.view_models.image_view.PreScrolledList;
import com.google.android.exoplayer2.ExoPlayer;

public class ImageViewFragment extends BasicFragment implements ViewHolderCallback, ItemClickCallback, PagerRecyclerView.PageChangeCallback {
    public static final String ITEM_ID = "ITEM_ID";
    private FragmentImageView2Binding mBinding;
    private ImageViewViewModel mViewModel;
    private RecyclerViewPreScrollHelper mRecyclerViewPreScrollHelper;
    private PageContentProcessorHelper mPageContentProcessorHelper;


    public static ImageViewFragment create(String itemId) {
        ImageViewFragment fragment = new ImageViewFragment();
        fragment.setArguments(BundleHelper.create(ITEM_ID, itemId));
        return fragment;
    }


    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        mBinding = FragmentImageView2Binding.inflate(inflater, container, false);

        prepareViewModel();
        preparePageContentProcessor();
        prepareRecyclerView();
        startWork();

        return mBinding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        mPageContentProcessorHelper.releaseCurrentPage();
        mBinding = null;
    }

    @Override
    public void onViewHolderCommand(ViewHolderCommand command) {
        switch (command) {
            case RELOAD:
                mViewModel.reloadItem();
                break;
            default:
                EnumUtils.throwUnknownValue(command);
        }
    }



    private void prepareViewModel() {
        mViewModel = DaggerViewModelsHelper.get(this, ImageViewViewModel.class);
    }

    private void preparePageContentProcessor() {
        ExoPlayer exoPlayer = new ExoPlayer.Builder(requireContext()).build();
        DualPageExoPlayer dualPageExoPlayer = new DualPageExoPlayer(exoPlayer);

        VideoPageProcessor videoPageProcessor = new VideoPageProcessor(dualPageExoPlayer);
        ImagePageProcessor imagePageProcessor = new ImagePageProcessor();

        mPageContentProcessorHelper = new PageContentProcessorHelper(imagePageProcessor, videoPageProcessor);
    }

    private void prepareRecyclerView() {
        PagerRecyclerView pagerRecyclerView = mBinding.pagerRecyclerView;
        pagerRecyclerView.setPageChangeCallback(this);

        new PagerSnapHelper().attachToRecyclerView(pagerRecyclerView);

        ItemViewHolderFactory itemViewHolderFactory = new ItemViewHolderFactory(requireContext(), this);
        ItemViewTypeDetectorFactory viewTypeDetectorFactory = App.getAppComponentStatic().getItemViewTypeDetectorFactory();

        PagerListAdapter pagerListAdapter = new PagerListAdapter(
                diffUtilCallback(),
                itemViewHolderFactory,
                viewTypeDetectorFactory,
                this);

        mRecyclerViewPreScrollHelper = new RecyclerViewPreScrollHelper(
                pagerRecyclerView,
                linearLayoutManager(), pagerListAdapter);
    }

    private void startWork() {

        Bundle arguments = getArguments();
        if (null == arguments) {
            showToast(R.string.ERROR_no_arguments);
            return;
        }

        final String itemId = arguments.getString(ITEM_ID, null);
        if (null == itemId) {
            showToast(R.string.ERROR_no_item_id);
            return;
        }

        mViewModel.setScrollOffsetItemId(itemId);
        mViewModel.getPreScrolledList().observe(getViewLifecycleOwner(), this::onPreScrolledListChanged);
    }

    private void onPreScrolledListChanged(PreScrolledList preScrolledList) {
        if (preScrolledList.isScrollRequired()) {
//            mPagerController.displayListFromOffset(preScrolledList.getList(), preScrolledList.startOffsetItemId);
            mRecyclerViewPreScrollHelper.displayWithPreScroll(preScrolledList.getList(), preScrolledList.startOffsetItemId);
        }
        else {
//            mPagerController.displayList(preScrolledList.getList());
            mRecyclerViewPreScrollHelper.displayFromBeginning(preScrolledList.getList());
        }
    }


    private DiffUtil.ItemCallback<CloudItem> diffUtilCallback() {
        return new DiffUtil.ItemCallback<CloudItem>() {
            @Override
            public boolean areItemsTheSame(@NonNull CloudItem oldItem, @NonNull CloudItem newItem) {
                return oldItem.id.equals(newItem.id);
            }

            @Override
            public boolean areContentsTheSame(@NonNull CloudItem oldItem, @NonNull CloudItem newItem) {
                final OpState oldImageOpState = oldItem.getImageState();
                final OpState newImageOpState = newItem.getImageState();

                final OpState oldLinkOpState = oldItem.getDownloadLinkState();
                final OpState newLinkOpState = newItem.getDownloadLinkState();

                if (oldLinkOpState.equals(newLinkOpState)) {
                    return oldImageOpState.equals(newImageOpState);
                } else {
                    return false;
                }
            }
        };
    }

    private LinearLayoutManager linearLayoutManager() {
        return new LinearLayoutManager(requireContext(), RecyclerView.HORIZONTAL, false);
    }

    @Override
    public void onItemClicked(View itemView, CloudItem cloudItem) {

    }

    @Override
    public void onFirstPageAttached(@NonNull PagerRecyclerView.Page page) {
        processNewPage(page);
    }

    @Override
    public void onPageChanged(@NonNull PagerRecyclerView.Page oldPage, @NonNull PagerRecyclerView.Page newPage) {
        processOldPage(oldPage);
        processNewPage(newPage);
    }

    private void processOldPage(@NonNull PagerRecyclerView.Page oldPage) {
        if (isReadyTypeViewHolder(oldPage.itemViewHolder))
            mPageContentProcessorHelper.releasePage(oldPage);
    }

    private void processNewPage(@NonNull PagerRecyclerView.Page newPage) {
        mViewModel.changeActiveItem(newPage.cloudItem);

        if (isReadyTypeViewHolder(newPage.itemViewHolder))
            mPageContentProcessorHelper.preparePage(newPage);
    }

    private boolean isReadyTypeViewHolder(ItemViewHolder viewHolder) {
        return viewHolder instanceof ContentReadyViewHolder;
    }
}
