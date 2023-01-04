package com.github.aakumykov.yandex_disk_monitor.view_models.interaction;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.github.aakumykov.yandex_disk_monitor.ItemTouchEvent;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.other.SingleLiveEvent;

/**
 * Используется как шина данных, для передачи событий вместо коллбеков.
 */
public class InteractionViewModel extends ViewModel {

    private final MutableLiveData<Boolean> mIsPageInTransitionMutableLiveData = new MutableLiveData<>();

    private final SingleLiveEvent<CloudItem> mItemClickSingleLiveEvent = new SingleLiveEvent<>();
    private final SingleLiveEvent<CloudItem> mItemLongClickSingleLiveEvent = new SingleLiveEvent<>();

    private final SingleLiveEvent<ItemTouchEvent> mItemTouchEventsSingleLiveEvent = new SingleLiveEvent<>();
    private final SingleLiveEvent<CloudItem> mItemTouchDownSingleLiveEvent = new SingleLiveEvent<>();
    private final SingleLiveEvent<CloudItem> mItemTouchUpSingleLiveEvent = new SingleLiveEvent<>();
    private final SingleLiveEvent<CloudItem> mItemTouchMoveSingleLiveEvent = new SingleLiveEvent<>();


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


    public void onItemLongClicked(CloudItem cloudItem) {
        mItemLongClickSingleLiveEvent.setValue(cloudItem);
    }

    public LiveData<CloudItem> getItemLongClickEvents() {
        return mItemLongClickSingleLiveEvent;
    }


    public void onItemTouchedDown(CloudItem cloudItem) {
        mItemTouchDownSingleLiveEvent.setValue(cloudItem);
        mItemTouchEventsSingleLiveEvent.setValue(ItemTouchEvent.DOWN(cloudItem));
    }

    public LiveData<CloudItem> getItemTouchDownEvents() {
        return mItemTouchDownSingleLiveEvent;
    }


    public void onItemTouchedUp(CloudItem cloudItem) {
        mItemTouchUpSingleLiveEvent.setValue(cloudItem);
        mItemTouchEventsSingleLiveEvent.setValue(ItemTouchEvent.UP(cloudItem));
    }

    public LiveData<CloudItem> getItemTouchUpEvents() {
        return mItemTouchUpSingleLiveEvent;
    }


    public void onItemTouchMove(CloudItem cloudItem) {
        mItemTouchMoveSingleLiveEvent.setValue(cloudItem);
        mItemTouchEventsSingleLiveEvent.setValue(ItemTouchEvent.MOVE(cloudItem));
    }

    public LiveData<CloudItem> getItemTouchMoveEvents() {
        return mItemTouchMoveSingleLiveEvent;
    }


    public LiveData<ItemTouchEvent> getItemTouchEvents() {
        return mItemTouchEventsSingleLiveEvent;
    }
}
