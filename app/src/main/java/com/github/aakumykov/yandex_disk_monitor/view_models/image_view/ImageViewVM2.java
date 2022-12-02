package com.github.aakumykov.yandex_disk_monitor.view_models.image_view;

import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.config.DirsConfig;
import com.github.aakumykov.yandex_disk_monitor.image_state.BusyImageState;
import com.github.aakumykov.yandex_disk_monitor.image_state.ErrorImageState;
import com.github.aakumykov.yandex_disk_monitor.image_state.SuccessImageState;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.repository.file_repository.ImageFileRepository;
import com.github.aakumykov.yandex_disk_monitor.some_state.AbstractState;
import com.github.aakumykov.yandex_disk_monitor.utils.EnumUtils;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.ImageDownloadingStarter;

import java.io.File;

public class ImageViewVM2 extends ViewModel {

    private static final String TAG = ImageViewVM2.class.getSimpleName();
    private final ImageFileRepository mImageFileRepository;
    private final CloudItemRepository mCloudItemRepository;
    private final ImageDownloadingStarter mImageDownloadingStarter;
    private final MutableLiveData<AbstractState> mImageStateMutableLiveData = new MutableLiveData<>();
    private LiveData<CloudItem> mItemLiveData;


    public ImageViewVM2(CloudItemRepository cloudItemRepository, ImageDownloadingStarter imageDownloadingStarter) {
        mCloudItemRepository = cloudItemRepository;
        mImageDownloadingStarter = imageDownloadingStarter;
        mImageFileRepository = new ImageFileRepository(new File(DirsConfig.IMAGES_DIR_NAME));
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        mItemLiveData.removeObserver(this::onCloudItemChanged);
    }

    public void startWork(String itemId) {
        setImageState(new BusyImageState());

        mItemLiveData = mCloudItemRepository.getItemAsLiveData(itemId);

        mItemLiveData.observeForever(this::onCloudItemChanged);
    }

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

    private void startLoadingImage(CloudItem cloudItem) {
        mImageDownloadingStarter.loadImageFor(cloudItem);
    }


    public LiveData<AbstractState> getImageState() {
        return mImageStateMutableLiveData;
    }

    private void setImageState(AbstractState state) {
        mImageStateMutableLiveData.setValue(state);
    }
}
