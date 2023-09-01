package com.github.aakumykov.yandex_disk_monitor.view_models.image_view;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.github.aakumykov.yandex_disk_monitor.config.ListSortingConfig;
import com.github.aakumykov.yandex_disk_monitor.enums.SoundFileState;
import com.github.aakumykov.yandex_disk_monitor.item_video_player.ItemVideoPlayer;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.VideoDownloadingStarter;

import java.util.List;

public class ItemViewingViewModel extends ViewModel {

    private static final String TAG = ItemViewingViewModel.class.getSimpleName();
    private final CloudItemRepository mCloudItemRepository;
    // TODO: вынести во ViewHolder и это
    private final MutableLiveData<SoundFileState> mSoundFileStateMutableLiveData = new MutableLiveData<>();
    private final ItemVideoPlayer mItemVideoPlayer;
    private final VideoDownloadingStarter mVideoDownloadingStarter;

    @Nullable private CloudItem mCurrentItem;


    public ItemViewingViewModel(CloudItemRepository cloudItemRepository,
                                ItemVideoPlayer itemVideoPlayer,
                                VideoDownloadingStarter videoDownloadingStarter) {
        mCloudItemRepository = cloudItemRepository;
        mItemVideoPlayer = itemVideoPlayer;
        mVideoDownloadingStarter = videoDownloadingStarter;
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        mItemVideoPlayer.stopAndRelease();
        mVideoDownloadingStarter.stopAllWork();
    }


    public void reloadItem(@NonNull CloudItem cloudItem) {
        mCloudItemRepository.resetItemState(cloudItem);
    }

    public LiveData<SoundFileState> getSoundFileState(@NonNull final String itemId) {
        LiveData<SoundFileState> ld =  mCloudItemRepository.getSoundFileState(itemId);
        return ld;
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
}