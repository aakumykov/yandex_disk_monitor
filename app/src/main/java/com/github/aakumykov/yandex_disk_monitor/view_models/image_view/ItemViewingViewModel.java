package com.github.aakumykov.yandex_disk_monitor.view_models.image_view;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.github.aakumykov.yandex_disk_monitor.comment_player_new.CommentPlayerStopController;
import com.github.aakumykov.yandex_disk_monitor.config.ListSortingConfig;
import com.github.aakumykov.yandex_disk_monitor.item_video_player.ItemVideoPlayer;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.VideoDownloadingStarter;

import java.util.List;

public class ItemViewingViewModel extends ViewModel {

    private static final String TAG = ItemViewingViewModel.class.getSimpleName();
    private final CloudItemRepository mCloudItemRepository;
    private final VideoDownloadingStarter mVideoDownloadingStarter;
    // TODO: вынести во ViewHolder и это
    private final ItemVideoPlayer mItemVideoPlayer;

    @Nullable private CloudItem mCurrentItem;

    private CommentPlayerStopController mCommentPlayerStopController;


    public ItemViewingViewModel(CloudItemRepository cloudItemRepository,
                                ItemVideoPlayer itemVideoPlayer,
                                VideoDownloadingStarter videoDownloadingStarter,
                                CommentPlayerStopController commentPlayerStopController) {
        mCloudItemRepository = cloudItemRepository;
        mItemVideoPlayer = itemVideoPlayer;
        mVideoDownloadingStarter = videoDownloadingStarter;
        mCommentPlayerStopController = commentPlayerStopController;
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        mItemVideoPlayer.stopAndRelease();
        mVideoDownloadingStarter.stopAllWork();
        mCommentPlayerStopController.sendStopEvent();
    }


    public void reloadItem(@NonNull CloudItem cloudItem) {
        mCloudItemRepository.resetItemState(cloudItem);
    }


    public void setCurrentItem(@NonNull CloudItem cloudItem) {
        mCurrentItem = cloudItem;
    }

    @Nullable
    public CloudItem getCurrentItem() {
        return mCurrentItem;
    }

    public LiveData<List<CloudItem>> getAllItemsList() {
        return mCloudItemRepository.getAllItems(ListSortingConfig.DEFAULT_SORTING_MODE);
    }

    @Deprecated
    public void reloadCurrentItem() {
        if (null != mCurrentItem)
            mCloudItemRepository.resetItemState(mCurrentItem);
        else
            Log.e(TAG, "reloadCurrentItem: current item is null");
    }

    public void probeBrakeDownloadLink() {
        mCloudItemRepository.probeBreakDownloadLink(mCurrentItem);
    }

    public void probeBrakePreview() {
        mCloudItemRepository.probeBreakPreview(mCurrentItem);
    }

    public void probeBrakeImage() {
        mCloudItemRepository.probeBreakImage(mCurrentItem);
    }

    public CommentPlayerStopController getCommentPlayerStopController() {
        return mCommentPlayerStopController;
    }
}