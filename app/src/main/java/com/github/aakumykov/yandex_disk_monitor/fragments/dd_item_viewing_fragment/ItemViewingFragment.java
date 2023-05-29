package com.github.aakumykov.yandex_disk_monitor.fragments.dd_item_viewing_fragment;

import android.content.ComponentName;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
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
import com.github.aakumykov.yandex_disk_monitor.comment_player.CommentPlayer;
import com.github.aakumykov.yandex_disk_monitor.comment_player_gui.CommentPlayerGUI;
import com.github.aakumykov.yandex_disk_monitor.comment_player_service.CommentPlayerService;
import com.github.aakumykov.yandex_disk_monitor.databinding.FragmentImageView2Binding;
import com.github.aakumykov.yandex_disk_monitor.dual_page_exo_player.DualPageExoPlayer;
import com.github.aakumykov.yandex_disk_monitor.enums.OpState;
import com.github.aakumykov.yandex_disk_monitor.item_view_recycler_view.ItemViewHolderFactory;
import com.github.aakumykov.yandex_disk_monitor.item_view_recycler_view.ViewHolderCallback;
import com.github.aakumykov.yandex_disk_monitor.item_view_recycler_view.ViewHolderCommand;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.pager_recyclerview.ItemClickCallback;
import com.github.aakumykov.yandex_disk_monitor.pager_recyclerview.PagerListAdapter;
import com.github.aakumykov.yandex_disk_monitor.pager_recyclerview.PagerRecyclerView;
import com.github.aakumykov.yandex_disk_monitor.pager_recyclerview.RecyclerViewPreScrollHelper;
import com.github.aakumykov.yandex_disk_monitor.pager_recyclerview.item_view_type_detector.ItemViewTypeDetectorFactory;
import com.github.aakumykov.yandex_disk_monitor.utils.BundleHelper;
import com.github.aakumykov.yandex_disk_monitor.utils.DaggerViewModelsHelper;
import com.github.aakumykov.yandex_disk_monitor.utils.EnumUtils;
import com.github.aakumykov.yandex_disk_monitor.view_models.image_view.ItemViewViewModel;
import com.github.aakumykov.yandex_disk_monitor.view_models.image_view.PreScrolledList;
import com.google.android.exoplayer2.ExoPlayer;

public class ItemViewingFragment extends BasicFragment
        implements ViewHolderCallback, ItemClickCallback, PagerRecyclerView.PageChangeCallback, ServiceConnection
{
    public static final String ITEM_ID = "ITEM_ID";
    private FragmentImageView2Binding mBinding;
    private ItemViewViewModel mItemViewViewModel;
    private RecyclerViewPreScrollHelper mRecyclerViewPreScrollHelper;
    private DualPageExoPlayer mDualPageExoPlayer;

    @Nullable CommentPlayer mCommentPlayer;
    private CommentPlayerGUI mCommentPlayerGUI;


    public static ItemViewingFragment create(String itemId) {
        ItemViewingFragment fragment = new ItemViewingFragment();
        fragment.setArguments(BundleHelper.create(ITEM_ID, itemId));
        return fragment;
    }


    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        mBinding = FragmentImageView2Binding.inflate(inflater, container, false);

        prepareCommentPlayerGUI();
        prepareDualPageExoPlayer();
        prepareRecyclerView();

        prepareViewModel();
        startWork();

        return mBinding.getRoot();
    }

    @Override
    public void onStart() {
        super.onStart();
        requireContext().startService(CommentPlayerService.intent(requireContext()));
        requireContext().bindService(CommentPlayerService.intent(requireContext()), this, 0);
    }

    @Override
    public void onStop() {
        super.onStop();
        releaseCommentPlayer();
        requireContext().stopService(CommentPlayerService.intent(requireContext()));
        requireContext().unbindService(this);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        mDualPageExoPlayer.release();
        mBinding = null;
    }

    @Override
    public void onViewHolderCommand(ViewHolderCommand command) {
        switch (command) {
            case RELOAD:
                mItemViewViewModel.reloadItem();
                break;
            default:
                EnumUtils.throwUnknownValue(command);
        }
    }



    private void prepareViewModel() {
        mItemViewViewModel = DaggerViewModelsHelper.get(this, ItemViewViewModel.class);

        mItemViewViewModel.getSoundFileState().observe(getViewLifecycleOwner(), mCommentPlayerGUI::onSoundStateChanged);
    }

    private void prepareCommentPlayerGUI() {
        mBinding.primaryPlayerButton.setOnClickListener(v -> onPlayerPlayPauseClicked());
        mBinding.secondaryPlayerButton.setOnClickListener(v -> onPlayerStopClicked());
        mCommentPlayerGUI = new CommentPlayerGUI(mBinding.primaryPlayerButton, mBinding.secondaryPlayerButton);
    }

    private void prepareDualPageExoPlayer() {
        mDualPageExoPlayer = new DualPageExoPlayer(exoPlayer());
    }

    private void prepareRecyclerView() {

        PagerRecyclerView pagerRecyclerView = mBinding.pagerRecyclerView;

        pagerRecyclerView.setPageChangeCallback(this);

        new PagerSnapHelper().attachToRecyclerView(pagerRecyclerView);

        ItemViewHolderFactory itemViewHolderFactory = new ItemViewHolderFactory(
                requireContext(),
                this,
                this,
                mDualPageExoPlayer);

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

        mItemViewViewModel.setScrollOffsetItemId(itemId);
        mItemViewViewModel.getPreScrolledList().observe(getViewLifecycleOwner(), this::onPreScrolledListChanged);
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

    @Override
    public void onPageDetached(@NonNull PagerRecyclerView.Page page) {
        onPlayerStopClicked();
    }

    private void processOldPage(@NonNull PagerRecyclerView.Page oldPage) {
//        mPageContentProcessorHelper.releasePage(oldPage);
        oldPage.itemViewHolder.release(oldPage.cloudItem);
    }

    private void processNewPage(@NonNull PagerRecyclerView.Page newPage) {
        mItemViewViewModel.changeActiveItem(newPage.cloudItem);
//        mPageContentProcessorHelper.preparePage(newPage);
        newPage.itemViewHolder.prepare(newPage.cloudItem);
    }


    private ExoPlayer exoPlayer() {
        return new ExoPlayer.Builder(requireContext()).build();
    }


    @Override
    public void onServiceConnected(ComponentName name, IBinder binder) {
        mCommentPlayer = CommentPlayerService.getFromBinder(binder).getCommentPlayer();
    }

    @Override
    public void onServiceDisconnected(ComponentName name) {
        releaseCommentPlayer();
    }

    private void releaseCommentPlayer() {
        mCommentPlayer = null;
    }


    private void onPlayerPlayPauseClicked() {
        if (null != mCommentPlayer)
            mCommentPlayer.playOrPause(mItemViewViewModel.getCurrentItem());
    }

    private void onPlayerStopClicked() {
        if (null != mCommentPlayer)
            mCommentPlayer.stop();
    }
}
