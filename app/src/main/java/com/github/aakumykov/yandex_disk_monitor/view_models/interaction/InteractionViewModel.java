package com.github.aakumykov.yandex_disk_monitor.view_models.interaction;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.other.SingleLiveEvent;

/**
 * Используется как шина данных, для передачи событий вместо коллбеков.
 */
public class InteractionViewModel extends ViewModel {

    private final MutableLiveData<Boolean> mIsPageInTransitionMutableLiveData = new MutableLiveData<>();
    private final SingleLiveEvent<CloudItem> mItemClickSingleLiveEvent = new SingleLiveEvent<>();


    public LiveData<Boolean> getIsPageInTransition() {
        return mIsPageInTransitionMutableLiveData;
    }

    public void setPageIsInTransition(Boolean aBoolean) {
        mIsPageInTransitionMutableLiveData.setValue(aBoolean);
    }


    public void onItemClicked(CloudItem cloudItem) {
        mItemClickSingleLiveEvent.setValue(cloudItem);
    }

    public LiveData<CloudItem> getItemClickEvents() {
        return mItemClickSingleLiveEvent;
    }
}
