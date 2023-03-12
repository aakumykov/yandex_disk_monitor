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
import com.github.aakumykov.yandex_disk_monitor.model.DownloadLinkInfo;
import com.github.aakumykov.yandex_disk_monitor.model.ImageInfo;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.utils.EnumUtils;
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

    @Nullable private CloudItem mActiveItem;
    @Nullable private ImageInfo mActiveImageInfo;

    @Nullable private LiveData<DownloadLinkInfo> mDownloadLinkInfoLiveData;
    private final Observer<DownloadLinkInfo> mDownloadLinkInfoObserver;

    @Nullable private LiveData<ImageInfo> mImageInfoLiveData;
    private final Observer<ImageInfo> mImageInfoObserver;


    public ImageViewViewModel2(CloudItemRepository cloudItemRepository,
                              ImageDownloadingStarter imageDownloadingStarter,
                              DownloadLinkLoadingStarter downloadLinkLoadingStarter,
                              SoundCheckerStarter soundCheckerStarter
    ) {
        mCloudItemRepository = cloudItemRepository;
        mImageDownloadingStarter = imageDownloadingStarter;
        mDownloadLinkLoadingStarter = downloadLinkLoadingStarter;

        mDownloadLinkInfoObserver = new Observer<DownloadLinkInfo>() {
            @Override
            public void onChanged(DownloadLinkInfo downloadLinkInfo) {
                onDownloadLinkInfoChanged(downloadLinkInfo);
            }
        };

        mImageInfoObserver = new Observer<ImageInfo>() {
            @Override
            public void onChanged(ImageInfo imageInfo) {
                onImageInfoChanged(imageInfo);
            }
        };
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        unsubscribeFromOldItemParts();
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
        mActiveItem = cloudItem;
        unsubscribeFromOldItemParts();
        subscribeToNewItemParts(cloudItem);
    }


    public void reloadItem() {
        if (null != mActiveItem)
            mCloudItemRepository.resetDownloadLinkState(mActiveItem.id);
        else
            Log.e(TAG, "Запрошена перезагрузка элемента, но поле активным элементом равно null");
    }


    private void subscribeToNewItemParts(@NonNull CloudItem cloudItem) {
        subscribeToDownloadLinkInfo(cloudItem.id);
        subscribeToImageInfo(cloudItem.id);
    }

    private void subscribeToDownloadLinkInfo(String itemId) {
        mDownloadLinkInfoLiveData = mCloudItemRepository.getDownloadLink(itemId);
        mDownloadLinkInfoLiveData.observeForever(mDownloadLinkInfoObserver);
    }

    private void subscribeToImageInfo(String itemId) {
        mImageInfoLiveData = mCloudItemRepository.getImageInfo(itemId);
        mImageInfoLiveData.observeForever(mImageInfoObserver);
    }


    private void unsubscribeFromOldItemParts() {
        unsubscribeFromOldDownloadLinkInfo();
        unsubscribeFromOldImageInfo();
    }

    private void unsubscribeFromOldDownloadLinkInfo() {
        if (null != mDownloadLinkInfoLiveData)
            mDownloadLinkInfoLiveData.removeObserver(mDownloadLinkInfoObserver);
    }

    private void unsubscribeFromOldImageInfo() {
        if (null != mImageInfoLiveData)
            mImageInfoLiveData.removeObserver(mImageInfoObserver);
        mActiveImageInfo = null;
    }


    private void onImageInfoChanged(ImageInfo imageInfo) {
        mActiveImageInfo = imageInfo;
    }


    private void onDownloadLinkInfoChanged(DownloadLinkInfo downloadLinkInfo) {
        switch (downloadLinkInfo.state) {
            case IDLE:
                mDownloadLinkLoadingStarter.getDownloadLinkFor(downloadLinkInfo);
                break;

            case SUCCESS:
                downloadImageIfNeeded(downloadLinkInfo);
                break;

            case BUSY:
            case ERROR:
                break;

            default:
                EnumUtils.throwUnknownValue(downloadLinkInfo.state);
        }
    }

    private void downloadImageIfNeeded(DownloadLinkInfo downloadLinkInfo) {

        // FIXME: сообщать об ошибке (сейчас бесконечно крутится крутилка)
        if (null == mActiveImageInfo) {
            Log.e(TAG, "Отсутствует ActiveImageInfo!");
            return;
        }

        final OpState imageOpState = mActiveImageInfo.imageState;

        if (OpState.ERROR == imageOpState || OpState.IDLE == imageOpState)
            mImageDownloadingStarter.loadImage(mActiveImageInfo.name,
                    mActiveImageInfo.downloadLink, mActiveImageInfo.fileName);
    }
}