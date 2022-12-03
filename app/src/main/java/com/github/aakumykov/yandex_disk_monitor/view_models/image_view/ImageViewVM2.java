package com.github.aakumykov.yandex_disk_monitor.view_models.image_view;

import androidx.arch.core.util.Function;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import com.github.aakumykov.yandex_disk_monitor.enums.OpState;
import com.github.aakumykov.yandex_disk_monitor.image_state.BusyImageState;
import com.github.aakumykov.yandex_disk_monitor.image_state.ErrorImageState;
import com.github.aakumykov.yandex_disk_monitor.image_state.IdleImageState;
import com.github.aakumykov.yandex_disk_monitor.image_state.SuccessImageState;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.some_state.AbstractState;
import com.github.aakumykov.yandex_disk_monitor.utils.EnumUtils;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.ImageDownloadingStarter;

public class ImageViewVM2 extends ViewModel {

    private static final String TAG = ImageViewVM2.class.getSimpleName();
    private final CloudItemRepository mCloudItemRepository;
    private final ImageDownloadingStarter mImageDownloadingStarter;
    private LiveData<CloudItem> mItemLiveData;
    private LiveData<AbstractState> mImageStateVirtualLiveData;


    public ImageViewVM2(CloudItemRepository cloudItemRepository, ImageDownloadingStarter imageDownloadingStarter) {
        mCloudItemRepository = cloudItemRepository;
        mImageDownloadingStarter = imageDownloadingStarter;
    }

    @Override
    protected void onCleared() {
        super.onCleared();
    }

    public void startWork(String itemId) {

        // Подписываюсь на CloudItem из репозитория
        mItemLiveData = mCloudItemRepository.getItemAsLiveData(itemId);

        // Формирую "виртуальный" статус картинки как совокупность статусов собственно
        // изображения и ссылки на загрузку изображения.
        mImageStateVirtualLiveData = Transformations.map(mItemLiveData, new Function<CloudItem, AbstractState>() {
            @Override
            public AbstractState apply(CloudItem cloudItem) {
                if (OpState.IDLE.equals(cloudItem.getImageState()))
                    return downloadLinkState2abstractState(cloudItem);
                else
                    return imageState2abstractState(cloudItem);
            }
        });
    }

    private AbstractState downloadLinkState2abstractState(CloudItem cloudItem) {

        final OpState downloadLinkState = cloudItem.getDownloadLinkState();

        switch (downloadLinkState) {
            case IDLE:
                return new IdleImageState();
            case BUSY:
                return new BusyImageState();
            case SUCCESS:
                // FIXME: здесб запускать загрузку изображения...
                return new SuccessImageState(cloudItem.getImageFilePath());
            case ERROR:
                return new ErrorImageState(cloudItem.getDownloadLinkError());
            default:
                throw new EnumUtils.UnknownValueException(downloadLinkState);
        }
    }

    private AbstractState imageState2abstractState(CloudItem cloudItem) {

        final OpState imageOpState = cloudItem.getImageState();

        switch (imageOpState) {
            case IDLE:
                return new IdleImageState();
            case BUSY:
                return new BusyImageState();
            case SUCCESS:
                return new SuccessImageState(cloudItem.getImageFilePath());
            case ERROR:
                return new ErrorImageState(cloudItem.getDownloadLinkError());
            default:
                throw new EnumUtils.UnknownValueException(imageOpState);
        }
    }

/*
    private void onCloudItemChanged(@Nullable CloudItem cloudItem) {

        if (null == cloudItem) {
            setImageState(new ErrorImageState(R.string.error_there_is_no_item));
            return;
        }

        switch (cloudItem.getImageState()) {
            case SUCCESS:
                setImageState(new SuccessImageState(cloudItem.getImageFilePath()));
                break;
            case BUSY:
                setImageState(new BusyImageState());
                break;
            case IDLE:
                startLoadingImage(cloudItem);
                break;
            case ERROR:
                setImageState(new ErrorImageState(cloudItem.getImageError()));
                break;
            default:
                EnumUtils.throwUnknownValue(cloudItem.getImageState());
        }

    }
*/

    private void startLoadingImage(CloudItem cloudItem) {
        mImageDownloadingStarter.loadImageFor(cloudItem);
    }


    public LiveData<AbstractState> getImageState() {
        return mImageStateVirtualLiveData;
    }

    public void setItemId(String itemId) {

    }
}
