package com.github.aakumykov.yandex_disk_monitor.view_models.image_view;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.github.aakumykov.yandex_disk_monitor.config.ListSortingConfig;
import com.github.aakumykov.yandex_disk_monitor.enums.OpState;
import com.github.aakumykov.yandex_disk_monitor.enums.SoundFileState;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.model.SoundFileInfo;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.DownloadLinkLoadingStarter;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.ImageDownloadingStarter;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.SoundCheckerStarter;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.VideoDownloadingStarter;

import java.util.List;

public class ItemViewViewModel extends ViewModel {

    private final CloudItemRepository mCloudItemRepository;

    private final ImageDownloadingStarter mImageDownloadingStarter;
    private final DownloadLinkLoadingStarter mDownloadLinkLoadingStarter;
    private final SoundCheckerStarter mSoundCheckerStarter;
    private final VideoDownloadingStarter mVideoDownloadingStarter;

//    @Nullable private CloudItem mActiveItem;
//    @Nullable private LiveData<CloudItem> mItemLiveData;
//    private final Observer<CloudItem> mItemObserver;

    private final MutableLiveData<SoundFileState> mSoundFileStateMutableLiveData = new MutableLiveData<>();

    @Nullable private CloudItem mCurrentItem;


    public ItemViewViewModel(CloudItemRepository cloudItemRepository,
                             ImageDownloadingStarter imageDownloadingStarter,
                             DownloadLinkLoadingStarter downloadLinkLoadingStarter,
                             SoundCheckerStarter soundCheckerStarter,
                             VideoDownloadingStarter videoDownloadingStarter
    ) {
        mCloudItemRepository = cloudItemRepository;
        mImageDownloadingStarter = imageDownloadingStarter;
        mDownloadLinkLoadingStarter = downloadLinkLoadingStarter;
        mSoundCheckerStarter = soundCheckerStarter;
        mVideoDownloadingStarter = videoDownloadingStarter;

//        mItemObserver = this::onItemChanged;
    }

    @Override
    protected void onCleared() {
        super.onCleared();
//        unsubscribeFromOldItem();
    }

    /*public void changeActiveItem(@NonNull CloudItem cloudItem) {
        mActiveItem = checkNotNull(cloudItem);

        unsubscribeFromOldItem();
        subscribeToNewItem();
    }*/

    /*public void reloadItem() {
        checkNotNull(mActiveItem);
        mCloudItemRepository.resetItemState(mActiveItem);
    }*/

    public void reloadItem2(@NonNull CloudItem cloudItem) {
        mCloudItemRepository.resetItemState(cloudItem);
    }


    /*private void unsubscribeFromOldItem() {
        if (null != mItemLiveData)
            mItemLiveData.removeObserver(mItemObserver);
    }*/

    /*private void subscribeToNewItem() {
        checkNotNull(mActiveItem);
        mItemLiveData = mCloudItemRepository.getItem(mActiveItem.id);
        mItemLiveData.observeForever(mItemObserver);
    }*/


    private void onItemChanged(CloudItem cloudItem) {

//        mActiveItem = cloudItem;

        if (!cloudItem.hasDownloadLink()) {
            getDownloadLinkFor(cloudItem);
            return;
        }

        if (cloudItem.isImage()) {
            if (cloudItem.hasImage()) {
                // Звук обрабатываю, только если картинка загружена.
                if (OpState.SUCCESS.equals(cloudItem.getImageState()))
                    processSoundFileState(cloudItem);
            }
            else {
                if (cloudItem.hasDownloadLink())
                    downloadImageFor(cloudItem);
            }
        }
    }

    private void downloadImageFor(CloudItem cloudItem) {
        if (OpState.isIdle(cloudItem.getImageState())) {
            mImageDownloadingStarter.loadImageFor(cloudItem);
        }
    }

    private void getDownloadLinkFor(CloudItem cloudItem) {
        if (OpState.isIdle(cloudItem.getDownloadLinkState())) {
            mDownloadLinkLoadingStarter.getDownloadLinkFor(cloudItem);
        }
    }

    public LiveData<SoundFileState> getSoundFileState() {
        return mSoundFileStateMutableLiveData;
    }

    private void processSoundFileState(CloudItem cloudItem) {

        final SoundFileState soundFileState = cloudItem.getSoundFileState();

        if (SoundFileState.UNKNOWN.equals(soundFileState))
            mSoundCheckerStarter.checkSoundExists(new SoundFileInfo(cloudItem));
        else
            mSoundFileStateMutableLiveData.setValue(soundFileState);
    }

    public void setCurrentItem(@NonNull CloudItem cloudItem) {
        mCurrentItem = cloudItem;
    }

    @Nullable
    public CloudItem getCurrentItem() {
        return mCurrentItem;
    }

    public void startDownloadVideo(String itemId) {
        mVideoDownloadingStarter.loadVideoFile(itemId);
    }

    public LiveData<List<CloudItem>> getAllItemsList() {
        return mCloudItemRepository.getAllItems(ListSortingConfig.DEFAULT_SORTING_MODE);
    }
}