package com.github.aakumykov.yandex_disk_monitor.view_models.image_view;

import static com.github.aakumykov.argument_utils.ArgumentUtils.checkNotNull;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Observer;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import com.github.aakumykov.yandex_disk_monitor.enums.OpState;
import com.github.aakumykov.yandex_disk_monitor.enums.SortingMode;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.pager_controller.item_view_type_detector.ItemViewTypeDetectorFactory;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.DownloadLinkLoadingStarter;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.ImageDownloadingStarter;

// TODO: --> ItemViewViewModel
public class ImageViewViewModel extends ViewModel {

    private final CloudItemRepository mCloudItemRepository;

    private final ItemViewTypeDetectorFactory mItemViewTypeDetectorFactory;

    private final ImageDownloadingStarter mImageDownloadingStarter;
    private final DownloadLinkLoadingStarter mDownloadLinkLoadingStarter;

    private final MutableLiveData<PreScrolledList> mPreScrolledListMutableLiveData = new MutableLiveData<>();
    private boolean mIsFirstRun = true;
    @Nullable private String mScrollOffsetItemId;

    @Nullable private CloudItem mActiveItem;
    @Nullable private LiveData<CloudItem> mItemLiveData;
    private final Observer<CloudItem> mItemObserver;

    public ImageViewViewModel(CloudItemRepository cloudItemRepository,
                              ItemViewTypeDetectorFactory itemViewTypeDetectorFactory,
                              ImageDownloadingStarter imageDownloadingStarter,
                              DownloadLinkLoadingStarter downloadLinkLoadingStarter
    ) {
        mCloudItemRepository = cloudItemRepository;
        mItemViewTypeDetectorFactory = itemViewTypeDetectorFactory;

        mImageDownloadingStarter = imageDownloadingStarter;
        mDownloadLinkLoadingStarter = downloadLinkLoadingStarter;

        mItemObserver = this::onItemChanged;
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        unsubscribeFromOldItem();
    }

    public void setScrollOffsetItemId(@NonNull String itemId) {
        /* Устанавливает id элемента, к которому нужно (предварительно) прокрутить список,
        только при первом открытии фрагмента.*/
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

    public LiveData<PreScrolledList> getPreScrolledList() {
        return Transformations.switchMap(mCloudItemRepository.getAllItems(SortingMode.TIME_REVERSE), list -> {
            mPreScrolledListMutableLiveData.setValue(new PreScrolledList(list, mScrollOffsetItemId));

            /* Первый раз нужно отдать PreScrolledList с установленным значением элемента,
            * к которому нужно прокрутить список. В последующем, это значение уже не нужно и
            * мешает: прокрутка сбрасывается к изначально запрошенному при обновлении списка,
            * а это не нужно, ведь пользователь может прокрутить его в другое место. */
            mScrollOffsetItemId = null;

            return mPreScrolledListMutableLiveData;
        });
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

        if (cloudItem.isImage() && !cloudItem.hasImage())
            downloadImageFor(cloudItem);
    }

    private void getDownloadLinkFor(CloudItem cloudItem) {
        if (OpState.isIdle(cloudItem.getDownloadLinkState())) {
            mDownloadLinkLoadingStarter.getDownloadLinkFor(cloudItem);
        }
    }

    private void downloadImageFor(CloudItem cloudItem) {
        if (OpState.isIdle(cloudItem.getImageState())) {
            mImageDownloadingStarter.loadImageFor(cloudItem);
        }
    }

}