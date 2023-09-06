package com.github.aakumykov.yandex_disk_monitor.fragments.dd_item_viewing_fragment;

import android.content.ComponentName;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.PagerSnapHelper;
import androidx.recyclerview.widget.RecyclerView;

import com.github.aakumykov.custom_exo_player.CustomExoPlayer;
import com.github.aakumykov.pager_recyclerview.PagerRecyclerView;
import com.github.aakumykov.yandex_disk_monitor.App;
import com.github.aakumykov.yandex_disk_monitor.BuildConfig;
import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.basics.BasicFragment;
import com.github.aakumykov.yandex_disk_monitor.comment_player.CommentPlayer;
import com.github.aakumykov.yandex_disk_monitor.comment_player_gui.CommentPlayerGUI;
import com.github.aakumykov.yandex_disk_monitor.comment_player_new.CommentPlayerNew;
import com.github.aakumykov.yandex_disk_monitor.comment_player_new.PlayerGUI;
import com.github.aakumykov.yandex_disk_monitor.comment_player_new.PlayerView;
import com.github.aakumykov.yandex_disk_monitor.comment_player_new.SoundPlayer;
import com.github.aakumykov.yandex_disk_monitor.comment_player_new.SoundRepository;
import com.github.aakumykov.yandex_disk_monitor.comment_player_new.TempFileHelper;
import com.github.aakumykov.yandex_disk_monitor.comment_player_service.CommentPlayerService;
import com.github.aakumykov.yandex_disk_monitor.config.RecorderConfig;
import com.github.aakumykov.yandex_disk_monitor.dagger2.AppComponent;
import com.github.aakumykov.yandex_disk_monitor.data_sources.SoundRemoteDataSource;
import com.github.aakumykov.yandex_disk_monitor.databinding.FragmentItemViewBinding;
import com.github.aakumykov.yandex_disk_monitor.enums.OpState;
import com.github.aakumykov.yandex_disk_monitor.enums.SoundFileState;
import com.github.aakumykov.yandex_disk_monitor.event_bus.FullScreenToggleEvent;
import com.github.aakumykov.yandex_disk_monitor.file_data_source.SoundLocalDataSource2;
import com.github.aakumykov.yandex_disk_monitor.file_data_source.file_name_generator.FileNameGenerator;
import com.github.aakumykov.yandex_disk_monitor.file_data_source.file_name_generator.SoundLocalFileNameGenerator;
import com.github.aakumykov.yandex_disk_monitor.interfaces.FullScreenableFragment;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasCustomActions;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasToolbar;
import com.github.aakumykov.yandex_disk_monitor.interfaces.HasTransparentToolbar;
import com.github.aakumykov.yandex_disk_monitor.interfaces.NotFitsSystemBars;
import com.github.aakumykov.yandex_disk_monitor.item_video_player.ItemVideoPlayer;
import com.github.aakumykov.yandex_disk_monitor.item_view.ItemViewHolderFactory;
import com.github.aakumykov.yandex_disk_monitor.item_view.pager_recyclerview.ItemClickCallback;
import com.github.aakumykov.yandex_disk_monitor.item_view.pager_recyclerview.ItemViewTypeDetector;
import com.github.aakumykov.yandex_disk_monitor.item_view.pager_recyclerview.PagerAdapter;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders.BasicViewHolder;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.other.CustomMenuAction;
import com.github.aakumykov.yandex_disk_monitor.utils.BundleHelper;
import com.github.aakumykov.yandex_disk_monitor.utils.DaggerViewModelsHelper;
import com.github.aakumykov.yandex_disk_monitor.view_models.global_actions.GlobalActionsViewModel;
import com.github.aakumykov.yandex_disk_monitor.view_models.image_view.ItemViewingViewModel;
import com.google.android.exoplayer2.ExoPlayer;

import org.greenrobot.eventbus.EventBus;

import java.util.List;

public class ItemViewingFragment extends BasicFragment
        implements ItemClickCallback,
        PagerRecyclerView.PageChangeCallback<CloudItem, BasicViewHolder>,
        ServiceConnection,
        HasCustomActions,
        HasToolbar,
        HasTransparentToolbar,
        NotFitsSystemBars,
        FullScreenableFragment, PlayerView {
    private static final String TAG = ItemViewingFragment.class.getSimpleName();
    public static final String ITEM_ID = "ITEM_ID";

    private FragmentItemViewBinding mBinding;

    private ItemViewingViewModel mItemViewingViewModel;
    private GlobalActionsViewModel mGlobalActionsViewModel;

    @Nullable CommentPlayer mCommentPlayer;
    private CommentPlayerGUI mCommentPlayerGUI;

    CommentPlayerNew mCommentPlayerNew;

    private ItemVideoPlayer mItemVideoPlayer;

    @Nullable private String mStartingItemId;

    private PagerAdapter mPagerAdapter;
    private LinearLayoutManager mLayoutManager;

    private LiveData<List<CloudItem>> mAllItemsLiveData;
    private Observer<List<CloudItem>> mAllItemsObserver;

    @Nullable private LiveData<SoundFileState> mSoundFileStateLiveData;
    private Observer<? super SoundFileState> mSoundFileStateObserver;


    public static ItemViewingFragment create(String itemId) {
        ItemViewingFragment fragment = new ItemViewingFragment();
        fragment.setArguments(BundleHelper.create(ITEM_ID, itemId));
        return fragment;
    }


    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        mBinding = FragmentItemViewBinding.inflate(inflater, container, false);

        prepareCommentPlayerNew();

//        prepareCommentPlayerGUI();
        prepareItemVideoPlayer();
        prepareViewModel();

        // prepareRecyclerView() вызывать непосредственно перед методом startWork(),
        // так как раньше подготавливаются компоненты для него.
        prepareRecyclerView();
        startWork(savedInstanceState);

        return mBinding.getRoot();
    }

    private void prepareCommentPlayerNew() {
        SoundPlayer soundPlayer = new SoundPlayer(new CustomExoPlayer(requireContext()));


        SoundLocalDataSource2 soundLocalDataSource2 = App.getAppComponentStatic().getSoundLocalDataSource2();
        SoundRemoteDataSource soundRemoteDataSource = App.getAppComponentStatic().getSoundRemoteDataSource();

        FileNameGenerator soundFileNameGenerator = new SoundLocalFileNameGenerator(RecorderConfig.FILE_EXTENSION);
        TempFileHelper tempFileHelper = new TempFileHelper(requireContext().getCacheDir(), soundFileNameGenerator);

        SoundRepository soundRepository = new SoundRepository(soundLocalDataSource2, soundRemoteDataSource, tempFileHelper);

        PlayerGUI playerGUI = new PlayerGUI(this);

        mCommentPlayerNew = new CommentPlayerNew(soundPlayer, soundRepository, playerGUI, getViewLifecycleOwner());
    }

    @Override
    public void onStart() {
        super.onStart();
        requireContext().startService(CommentPlayerService.intent(requireContext()));
        requireContext().bindService(CommentPlayerService.intent(requireContext()), this, 0);

        mAllItemsLiveData.observe(getViewLifecycleOwner(), mAllItemsObserver);
    }

    @Override
    public void onStop() {
        super.onStop();
        releaseCommentPlayer();
        requireContext().stopService(CommentPlayerService.intent(requireContext()));
        requireContext().unbindService(this);

        mAllItemsLiveData.removeObserver(mAllItemsObserver);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        mBinding = null;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }

    private void prepareRecyclerView() {

        final AppComponent appComponent = App.getAppComponentStatic();

        final MyPagerRecyclerView pagerRecyclerView = mBinding.pagerRecyclerView;

        pagerRecyclerView.setItemAnimator(null);

        pagerRecyclerView.setPageChangeCallback(this);

        new PagerSnapHelper().attachToRecyclerView(pagerRecyclerView);

        ItemViewTypeDetector itemViewTypeDetector = new ItemViewTypeDetector();

        ItemViewHolderFactory itemViewHolderFactory = appComponent
                .getItemViewHolderFactoryNewAssistedFactory().create(requireContext(),
                        this, this);

        mPagerAdapter = new PagerAdapter(
                diffUtilCallback(),
                itemViewTypeDetector,
                itemViewHolderFactory);

        /* Не работает. Для сохранения положения прокрутки устанавливаю адаптер в RecyclerView
        после отправки туда списка.*/
        mPagerAdapter.setStateRestorationPolicy(RecyclerView.Adapter.StateRestorationPolicy.PREVENT_WHEN_EMPTY);
        pagerRecyclerView.setAdapter(mPagerAdapter);

        mLayoutManager = new LinearLayoutManager(requireContext(), RecyclerView.HORIZONTAL, false);
        pagerRecyclerView.setLayoutManager(mLayoutManager);
    }

    private void prepareCommentPlayerGUI() {
        mBinding.primaryPlayerButton.setOnClickListener(v -> playPauseCommentPlayer());
        mBinding.secondaryPlayerButton.setOnClickListener(v -> stopCommentPlayer());
        mCommentPlayerGUI = new CommentPlayerGUI(mBinding.primaryPlayerButton, mBinding.secondaryPlayerButton);
    }

    private void prepareItemVideoPlayer() {
        mItemVideoPlayer = App.getAppComponentStatic().getItemVideoPlayer();
        getLifecycle().addObserver(mItemVideoPlayer);
    }


    private void prepareViewModel() {

        mItemViewingViewModel = DaggerViewModelsHelper.get(this, ItemViewingViewModel.class);
        mGlobalActionsViewModel = DaggerViewModelsHelper.get(requireActivity(), GlobalActionsViewModel.class);

        // TODO: обратная сортировка
        mAllItemsLiveData = mItemViewingViewModel.getAllItemsList();
        mAllItemsObserver = new Observer<List<CloudItem>>() {
            @Override
            public void onChanged(List<CloudItem> list) {
                onListChanged(list);
            }
        };
    }


    private void startWork(@Nullable Bundle savedInstanceState) {

        if (null == savedInstanceState) {

            // FIXME: зачем это?
            Bundle arguments = getArguments();
            if (null == arguments) {
                showToast(R.string.ERROR_no_arguments);
                return;
            }

            mStartingItemId = arguments.getString(ITEM_ID, null);
            if (null == mStartingItemId)
                showToast(R.string.ERROR_no_item_id);
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        // FIXME: зачем?
        mBinding.pagerRecyclerView.setSaveEnabled(true);
    }

    @Override
    public void onResume() {
        super.onResume();
    }

    private void onListChanged(List<CloudItem> list) {

        mPagerAdapter.submitList(list);

        if (null != mStartingItemId) {
            mLayoutManager.scrollToPosition(positionOfItemWithId(list, mStartingItemId));
            mStartingItemId = null;
        }

//        mBinding.pagerRecyclerView.setAdapter(mPagerAdapter);
    }


    @Override
    public void onRootViewClicked(CloudItem cloudItem) {
        requestToggleFullScreen();
    }

    @Override
    public void onItemClicked(View itemView, CloudItem cloudItem) {
        requestToggleFullScreen();
    }

    private void requestToggleFullScreen() {
        EventBus.getDefault().post(new FullScreenToggleEvent());
    }

    @Override
    public void onItemErrorClicked(View itemView, CloudItem cloudItem) {
        mItemViewingViewModel.reloadItem(cloudItem);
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


    private void playPauseCommentPlayer() {
        if (null != mCommentPlayer)
            mCommentPlayer.playOrPause(mItemViewingViewModel.getCurrentItem());
    }

    private void stopCommentPlayer() {
        if (null != mCommentPlayer)
            mCommentPlayer.stop();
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

                final OpState oldPreviewState = oldItem.getPreviewState();
                final OpState newPreviewState = newItem.getPreviewState();

                final OpState oldVideoOpState = oldItem.getVideoFileState();
                final OpState newVideoOpState = newItem.getVideoFileState();

                if (!oldLinkOpState.equals(newLinkOpState))
                    return false;

                if (!oldPreviewState.equals(newPreviewState))
                    return false;

                if (!oldVideoOpState.equals(newVideoOpState))
                    return false;

                return oldImageOpState.equals(newImageOpState);
            }
        };
    }

    private LinearLayoutManager linearLayoutManager() {
        return new LinearLayoutManager(requireContext(), RecyclerView.HORIZONTAL, false);
    }

    private ExoPlayer exoPlayer() {
        return new ExoPlayer.Builder(requireContext()).build();
    }


    /*private void releasePagerPages() {
        if (null != mOldPage)
            mOldPage.viewHolder.release();

        if (null != mNewPage)
            mNewPage.viewHolder.release();
    }*/


    private int positionOfItemWithId(List<CloudItem> list, @NonNull String itemId) {
        for (int i=0; i<list.size(); i++) {
            CloudItem cloudItem = list.get(i);
            if (itemId.equals(cloudItem.id))
                return i;
        }
        return -1;
    }

    @Override
    public Toolbar getToolbar() {
        return mBinding.toolbarInclude.toolbar;
    }

    @Override
    public CustomMenuAction[] getCustomActions() {

        final CustomMenuAction[] actions = new CustomMenuAction[4];

        actions[0] = new CustomMenuAction(
                        R.id.reloadImage,
                        R.drawable.ic_refresh,
                        R.string.MENU_ITEM_refresh,
                        true,
                        () -> mItemViewingViewModel.reloadCurrentItem()
                );

        if (BuildConfig.DEBUG) {
            actions[1] = new CustomMenuAction(
                    R.id.actionBrakeDownloadLink,
                    R.drawable.ic_probe_action_broken_link,
                    R.string.MENU_ITEM_probe_brake_link,
                    true,
                    false,
                    () -> mItemViewingViewModel.probeBrakeDownloadLink()
            );

            actions[2] = new CustomMenuAction(
                    R.id.actionBrakePreview,
                    R.drawable.ic_probe_action_broken_preview,
                    R.string.MENU_ITEM_probe_brake_preview,
                    true,
                    false,
                    () -> mItemViewingViewModel.probeBrakePreview()
            );

            actions[3] = new CustomMenuAction(
                    R.id.actionBrakeImage,
                    R.drawable.ic_probe_action_broken_image,
                    R.string.MENU_ITEM_probe_brake_image,
                    true,
                    false,
                    () -> mItemViewingViewModel.probeBrakeImage()
            );
        }

        return actions;
    }


    @Override
    public void onFirstPageAttached(PagerRecyclerView.Page<CloudItem, BasicViewHolder> page) {
        Log.d(TAG, "onFirstPageAttached(), "+page.listItem.name);
        page.viewHolder.prepareOnPageChange();
        mItemViewingViewModel.setCurrentItem(page.listItem);
//        processNewCloudItem(page.listItem);
        mCommentPlayerNew.activate(page.listItem.hasAudioComment());
    }

    @Override
    public void onPageChanged(PagerRecyclerView.Page<CloudItem, BasicViewHolder> oldPage,
                              PagerRecyclerView.Page<CloudItem, BasicViewHolder> newPage
    ) {
        Log.d(TAG, "onPageChanged(), "+oldPage.listItem.name+" --> "+newPage.listItem.name);
        oldPage.viewHolder.releaseOnPageChange(); // FIXME: придумать бы менее жёсткое название...
        newPage.viewHolder.prepareOnPageChange();
        mItemViewingViewModel.setCurrentItem(newPage.listItem);
//        processNewCloudItem(newPage.listItem);
        mCommentPlayerNew.activate(newPage.listItem.hasAudioComment());
    }

    private void processNewCloudItem(final CloudItem cloudItem) {

        if (null == mSoundFileStateObserver)
            mSoundFileStateObserver = new Observer<SoundFileState>() {
                @Override
                public void onChanged(SoundFileState soundFileState) {
                    mCommentPlayerGUI.onSoundStateChanged(soundFileState);
                }
            };


        if (null != mSoundFileStateLiveData) {
            mSoundFileStateLiveData.removeObserver(mSoundFileStateObserver);
            mSoundFileStateLiveData = null;
        }


        // FIXME: не факт, что это нужно
        if (cloudItem.hasAudioComment()) {
            Log.d(TAG, "has audio comment: "+cloudItem.name);
            mCommentPlayerGUI.show();
        }
        else {
            Log.d(TAG, "has not audio comment: "+cloudItem.name);
            mCommentPlayerGUI.hide();
            return;
        }


        mSoundFileStateLiveData = mItemViewingViewModel.getSoundFileState(cloudItem.id);
        mSoundFileStateLiveData.observe(getViewLifecycleOwner(), mSoundFileStateObserver);
    }

    @NonNull @Override
    public ImageView getPlayPauseButton() {
        return mBinding.primaryPlayerButton;
    }

    @NonNull @Override
    public ImageView getStopButton() {
        return mBinding.secondaryPlayerButton;
    }
}
