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

    @Nullable private LiveData<ImageInfo> mImageInfoLiveData;
    private final Observer<ImageInfo> mImageInfoObserver;

    @Nullable private LiveData<DownloadLinkInfo> mDownloadLinkInfoLiveData;
    private final Observer<DownloadLinkInfo> mDownloadLinkInfoObserver;



    public ImageViewViewModel2(CloudItemRepository cloudItemRepository,
                              ImageDownloadingStarter imageDownloadingStarter,
                              DownloadLinkLoadingStarter downloadLinkLoadingStarter,
                              SoundCheckerStarter soundCheckerStarter
    ) {
        mCloudItemRepository = cloudItemRepository;
        mImageDownloadingStarter = imageDownloadingStarter;
        mDownloadLinkLoadingStarter = downloadLinkLoadingStarter;

        mImageInfoObserver = new Observer<ImageInfo>() {
            @Override
            public void onChanged(ImageInfo imageInfo) {
                onImageInfoChanged(imageInfo);
            }
        };

        mDownloadLinkInfoObserver = new Observer<DownloadLinkInfo>() {
            @Override
            public void onChanged(DownloadLinkInfo downloadLinkInfo) {
                onDownloadLinkInfoChanged(downloadLinkInfo);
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


    private void unsubscribeFromOldItemParts() {
        if (null != mImageInfoLiveData)
            mImageInfoLiveData.removeObserver(mImageInfoObserver);
    }

    private void subscribeToNewItemParts(@NonNull CloudItem cloudItem) {
        mImageInfoLiveData = mCloudItemRepository.getImageInfo(cloudItem.id);
        mImageInfoLiveData.observeForever(mImageInfoObserver);

        mDownloadLinkInfoLiveData = mCloudItemRepository.getDownloadLink(cloudItem.id);
        mDownloadLinkInfoLiveData.observeForever(mDownloadLinkInfoObserver);
    }


    private void onImageInfoChanged(ImageInfo imageInfo) {

        mActiveImageInfo = imageInfo;

        switch (imageInfo.imageState) {
            case IDLE:
//                mImageDownloadingStarter.loadImageFor(imageInfo);
                break;

            case ERROR:
                Log.d(TAG, "onImageInfoChanged()");
                break;

            case BUSY:
            case SUCCESS:
                break;

            default:
                EnumUtils.throwUnknownValue(imageInfo.imageState);
        }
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
        if (null == mActiveItem || null == mActiveImageInfo)
            return;

        final OpState imageOpState = mActiveImageInfo.imageState;

        if (OpState.ERROR == imageOpState || OpState.IDLE == imageOpState)
            mImageDownloadingStarter.loadImage(mActiveItem.name, downloadLinkInfo.downloadLink, mActiveItem.fileName);
    }
}