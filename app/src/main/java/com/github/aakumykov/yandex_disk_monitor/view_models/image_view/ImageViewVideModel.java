package com.github.aakumykov.yandex_disk_monitor.view_models.image_view;

import android.util.Log;

import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;

public class ImageViewVideModel extends ViewModel {

    private static final String TAG = ImageViewVideModel.class.getSimpleName();
    private final CloudItemRepository mCloudItemRepository;
    private final MutableLiveData<CloudItem> mCloudItemMutableLiveData = new MutableLiveData<>();


    public ImageViewVideModel(CloudItemRepository cloudItemRepository) {
        mCloudItemRepository = cloudItemRepository;
        Log.d(TAG, "");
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
        }
    }
}
