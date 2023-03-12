package com.github.aakumykov.yandex_disk_monitor.view_models.image_view;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.arch.core.util.Function;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Observer;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import com.github.aakumykov.yandex_disk_monitor.enums.OpState;
import com.github.aakumykov.yandex_disk_monitor.enums.SortingMode;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.DownloadLinkLoadingStarter;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.ImageDownloadingStarter;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.SoundCheckerStarter;

import java.util.List;

public class ImageViewViewModel2 extends ViewModel {

    private static final String TAG = ImageViewViewModel2.class.getSimpleName();

    private final CloudItemRepository mCloudItemRepository;
    private final ImageDownloadingStarter mImageDownloadingStarter;
    private final DownloadLinkLoadingStarter mDownloadLinkLoadingStarter;

    private final MutableLiveData<PreScrolledList> mPreScrolledListMutableLiveData = new MutableLiveData<>();
    private boolean mIsFirstRun = true;
    @Nullable private String mScrollOffsetItemId;

    @Nullable private CloudItem mCurrentItem;
    @Nullable private LiveData<CloudItem> mItemLiveData;
    private final Observer<CloudItem> mItemObserver;


    public ImageViewViewModel2(CloudItemRepository cloudItemRepository,
                              ImageDownloadingStarter imageDownloadingStarter,
                              DownloadLinkLoadingStarter downloadLinkLoadingStarter,
                              SoundCheckerStarter soundCheckerStarter
    ) {
        mCloudItemRepository = cloudItemRepository;
        mImageDownloadingStarter = imageDownloadingStarter;
        mDownloadLinkLoadingStarter = downloadLinkLoadingStarter;

        mItemObserver = new Observer<CloudItem>() {
            @Override
            public void onChanged(CloudItem cloudItem) {
                onItemChanged(cloudItem);
            }
        };
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        unsubscribeFromOldItem();
    }


    /**
     * Метод устанавливает id элемента, с которого следует начать отображение списка,
     * но только в первый раз. Последующие вызовы будут стирать значение, в результате
     * чего список будет отображаться без предварительной прокрутки.
     * @param itemId id того элемента (CloudItem), с которого начинается просмотр списка.
     */
    public void setOffsetItemIdOneShot(@NonNull String itemId) {
        if (mIsFirstRun) {
            mIsFirstRun = false;
            mScrollOffsetItemId = itemId;
        }
        else {
            mScrollOffsetItemId = null;
        }
    }

    public LiveData<PreScrolledList> getPreScrolledList() {
        return Transformations.switchMap(mCloudItemRepository.getAllItems(SortingMode.TIME_REVERSE), new Function<List<CloudItem>, LiveData<PreScrolledList>>() {
            @Override
            public LiveData<PreScrolledList> apply(List<CloudItem> list) {
                mPreScrolledListMutableLiveData.setValue(new PreScrolledList(list, mScrollOffsetItemId));
                return mPreScrolledListMutableLiveData;
            }
        });
    }


    public void setActiveItem(@NonNull CloudItem cloudItem) {
        mCurrentItem = cloudItem;

        unsubscribeFromOldItem();
        subscribeToNewItem(cloudItem.id);
    }


    public void reloadItem() {

        if (null == mCurrentItem) {
            Log.e(TAG, "Запрошена перезагрузка элемента, но поле активным элементом равно null");
            return;
        }

        preventListScrollOnChange();
        mCloudItemRepository.resetItemState(mCurrentItem);
    }


    private void unsubscribeFromOldItem() {
        if (null != mItemLiveData)
            mItemLiveData.removeObserver(mItemObserver);
        mCurrentItem = null;
    }

    private void subscribeToNewItem(String itemId) {
        mItemLiveData = mCloudItemRepository.getItem(itemId);
        mItemLiveData.observeForever(mItemObserver);
    }


    private void onItemChanged(CloudItem cloudItem) {
        mCurrentItem = cloudItem;

        preventListScrollOnChange();

        if (!cloudItem.hasImage() && cloudItem.hasDownloadLink())
            downloadImageFor(cloudItem);
        else if (!cloudItem.hasDownloadLink())
            getDownloadLinkFor(cloudItem);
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

    private void preventListScrollOnChange() {
        mScrollOffsetItemId = null;
    }
}