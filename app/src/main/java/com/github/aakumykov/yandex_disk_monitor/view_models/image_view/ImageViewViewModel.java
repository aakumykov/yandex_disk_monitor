package com.github.aakumykov.yandex_disk_monitor.view_models.image_view;

import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.github.aakumykov.yandex_disk_monitor.enums.SoundState;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.SoundDownloadingStarter;

public class ImageViewViewModel extends ViewModel {

    private static final String TAG = ImageViewViewModel.class.getSimpleName();

    private final CloudItemRepository mCloudItemRepository;
    private final SoundDownloadingStarter mSoundDownloadingStarter;

    private final MutableLiveData<CloudItem> mCloudItemMutableLiveData = new MutableLiveData<>();
    private final MutableLiveData<SoundState> mSoundStateMutableLiveData = new MutableLiveData<>();


    public ImageViewViewModel(CloudItemRepository cloudItemRepository,
                              SoundDownloadingStarter soundDownloadingStarter
    ) {
        mCloudItemRepository = cloudItemRepository;
        mSoundDownloadingStarter = soundDownloadingStarter;
    }


    public LiveData<CloudItem> getCloudItemLiveData() {
        return mCloudItemMutableLiveData;
    }

    public void startWork(String itemId) {
        // TODO: обработка null
//        if (null == itemId)

        @Nullable
        CloudItem cloudItem = mCloudItemRepository.getItem(itemId);
        if (null != cloudItem) {
            mCloudItemMutableLiveData.postValue(cloudItem);

            if (SoundState.EXISTS_REMOTELY.equals(cloudItem.getSoundState()))
                loadSoundFile(cloudItem.id);
        }


    }

    private void loadSoundFile(String itemId) {
        mSoundDownloadingStarter.loadSoundFile(itemId);
    }
}
