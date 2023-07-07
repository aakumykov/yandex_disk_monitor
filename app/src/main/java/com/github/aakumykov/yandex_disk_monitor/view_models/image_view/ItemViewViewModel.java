package com.github.aakumykov.yandex_disk_monitor.view_models.image_view;

import static com.github.aakumykov.argument_utils.ArgumentUtils.checkNotNull;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModel;

import com.github.aakumykov.yandex_disk_monitor.enums.OpState;
import com.github.aakumykov.yandex_disk_monitor.enums.SortingMode;
import com.github.aakumykov.yandex_disk_monitor.enums.SoundFileState;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.model.SoundFileInfo;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.DownloadLinkLoadingStarter;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.ImageDownloadingStarter;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.SoundCheckerStarter;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.VideoDownloadingStarter;

import java.util.List;

// TODO: --> ItemViewViewModel
public class ItemViewViewModel extends ViewModel {

    private final CloudItemRepository mCloudItemRepository;
    private final ImageDownloadingStarter mImageDownloadingStarter;
    private final DownloadLinkLoadingStarter mDownloadLinkLoadingStarter;
    private final SoundCheckerStarter mSoundCheckerStarter;
    private final VideoDownloadingStarter mVideoDownloadingStarter;

    private boolean mIsFirstRun = true;

    @Nullable private CloudItem mActiveItem;
    @Nullable private LiveData<CloudItem> mItemLiveData;
    private final Observer<CloudItem> mItemObserver;
    @Nullable private String mScrollOffsetItemId;

    private final MutableLiveData<PreScrolledItemsList> mPreScrolledListMutableLiveData = new MutableLiveData<>();
    private final MutableLiveData<SoundFileState> mSoundFileStateMutableLiveData = new MutableLiveData<>();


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

        mItemObserver = this::onItemChanged;

        subscribeToListForUseInPreScrolledList();
    }

    private void subscribeToListForUseInPreScrolledList() {
        mCloudItemRepository.getAllItems(SortingMode.BY_FILE_CREATION_TIME_FROM_OLD_TO_NEW)
                        .observeForever(new Observer<List<CloudItem>>() {
                            @Override
                            public void onChanged(List<CloudItem> list) {
                                mPreScrolledListMutableLiveData.setValue(new PreScrolledItemsList(list, mScrollOffsetItemId));
                                /* Первый раз нужно отдать PreScrolledItemsList с установленным значением элемента,
                                 * к которому нужно прокрутить список. В последующем, это значение уже не нужно и
                                 * мешает: прокрутка сбрасывается к изначально запрошенному при обновлении списка,
                                 * а это не нужно, ведь пользователь может прокрутить его в другое место. */
                                mScrollOffsetItemId = null;
                            }
                        });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        unsubscribeFromOldItem();
    }

    public void setScrollOffsetItemId(@NonNull String itemId) {
        /* Устанавливает id элемента, к которому нужно (предварительно) прокрутить список.
        Это делается только при первом открытии фрагмента.*/
        if (mIsFirstRun) {
            mIsFirstRun = false;
            mScrollOffsetItemId = itemId;
        }
    }

    public void changeActiveItem(@NonNull CloudItem cloudItem) {
        mActiveItem = checkNotNull(cloudItem);

        unsubscribeFromOldItem();
        subscribeToNewItem();
    }

    // FIXME: сомнительная конструкция
    public LiveData<PreScrolledItemsList> getPreScrolledList() {
        return mPreScrolledListMutableLiveData;
    }

    public void reloadItem() {
        checkNotNull(mActiveItem);
        mCloudItemRepository.resetItemState(mActiveItem);
    }


    private void unsubscribeFromOldItem() {
        if (null != mItemLiveData)
            mItemLiveData.removeObserver(mItemObserver);
    }

    private void subscribeToNewItem() {
        checkNotNull(mActiveItem);
        mItemLiveData = mCloudItemRepository.getItem(mActiveItem.id);
        mItemLiveData.observeForever(mItemObserver);
    }


    private void onItemChanged(CloudItem cloudItem) {

        mActiveItem = cloudItem;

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

    @Nullable
    public CloudItem getCurrentItem() {
        return mActiveItem;
    }

    public void startDownloadVideo(String itemId) {
        mVideoDownloadingStarter.loadVideoFile(itemId);
    }

    public void probeUpdateVideoItem() {
        if (null != mActiveItem) {
            if (OpState.isBusy(mActiveItem.getVideoFileState()))
                mCloudItemRepository.markAsVideoDownloadingSuccess(mActiveItem.id);
            else
                mCloudItemRepository.markAsVideoDownloadingBusy(mActiveItem.id);
        }
    }
}