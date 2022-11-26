package com.github.aakumykov.yandex_disk_monitor.view_models.item_view;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.data_sources.SoundRemoteDataSource;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.page_state.PageState;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.repository.file_repository.ImageFileRepository;

import java.io.File;

public class ItemViewViewModel extends ViewModel {

    private final MutableLiveData<PageState> mPageStateMutableLiveData = new MutableLiveData<>();
    private final MutableLiveData<File> mImageFileMutableLiveData = new MutableLiveData<>();

    private final CloudItemRepository mCloudItemRepository;
    private final SoundRemoteDataSource mSoundRemoteDataSource;
    private final ImageFileRepository mImageFileRepository;

    public ItemViewViewModel(CloudItemRepository cloudItemRepository,
                             SoundRemoteDataSource soundRemoteDataSource,
                             ImageFileRepository imageFileRepository
    ) {
        mCloudItemRepository = cloudItemRepository;
        mSoundRemoteDataSource = soundRemoteDataSource;
        mImageFileRepository = imageFileRepository;
    }


    public LiveData<File> getImageFile() {
        return mImageFileMutableLiveData;
    }

    public LiveData<PageState> getPageState() {
        return mPageStateMutableLiveData;
    }

    public void startDisplayingItem(String itemId) {

        final CloudItem cloudItem = mCloudItemRepository.getItem(itemId);
        if (null == cloudItem) {
            setPageState(new PageState.Error(R.string.error_item_not_found));
            return;
        }

        if (mImageFileRepository.hasFile(cloudItem.name)) {
            mImageFileMutableLiveData.postValue(mImageFileRepository.getFile(cloudItem.name));
            setPageState(new PageState.Success());
            return;
        }

        setPageState(new PageState.Busy(R.string.loading_image));
    }


    private void setPageState(PageState pageState) {
        mPageStateMutableLiveData.setValue(pageState);
    }
}
