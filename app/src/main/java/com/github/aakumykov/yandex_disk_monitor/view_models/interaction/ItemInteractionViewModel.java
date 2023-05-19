package com.github.aakumykov.yandex_disk_monitor.view_models.interaction;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.github.aakumykov.yandex_disk_monitor.dagger2.annotations.AppScope;
import com.github.aakumykov.yandex_disk_monitor.events.ItemTouchEvent;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.other.SingleLiveEvent;

/**
 * Используется как шина данных, для передачи событий вместо коллбеков.
 */
@AppScope
public class ItemInteractionViewModel extends ViewModel {

//    private final int RANDOM_INT = new Random().nextInt(100);

    private static final String TAG = ItemInteractionViewModel.class.getSimpleName();

    private final SingleLiveEvent<CloudItem> mItemClickSingleLiveEvent = new SingleLiveEvent<>();

    private final SingleLiveEvent<CloudItem> mItemLongClickSingleLiveEvent = new SingleLiveEvent<>();

    private final SingleLiveEvent<ItemTouchEvent> mItemTouchEventsSingleLiveEvent = new SingleLiveEvent<>();

    private final SingleLiveEvent<CloudItem> mItemTouchDownSingleLiveEvent = new SingleLiveEvent<>();
    private final SingleLiveEvent<CloudItem> mItemTouchUpSingleLiveEvent = new SingleLiveEvent<>();
    private final SingleLiveEvent<CloudItem> mItemTouchMoveSingleLiveEvent = new SingleLiveEvent<>();


    public ItemInteractionViewModel() {
        Log.d(TAG, "ItemInteractionViewModel()");
    }

    // Click
    public void onItemClicked(CloudItem cloudItem) {
        mItemClickSingleLiveEvent.setValue(cloudItem);
    }

    public LiveData<CloudItem> getItemClickEvents() {
        return mItemClickSingleLiveEvent;
    }


    // LongClick
    public void onItemLongClicked(CloudItem cloudItem) {
        mItemLongClickSingleLiveEvent.setValue(cloudItem);
    }

    public LiveData<CloudItem> getItemLongClickEvents() {
        return mItemLongClickSingleLiveEvent;
    }


    // Все события прикосновения к элементу
    public LiveData<ItemTouchEvent> getItemTouchEvents() {
        return mItemTouchEventsSingleLiveEvent;
    }


    // Отдельные события прикосновения к элементу
    // Постановка пальца
    public void onItemTouchedDown(CloudItem cloudItem) {
        mItemTouchDownSingleLiveEvent.setValue(cloudItem);
        mItemTouchEventsSingleLiveEvent.setValue(ItemTouchEvent.DOWN(cloudItem));
    }

    public LiveData<CloudItem> getItemTouchDownEvents() {
        return mItemTouchDownSingleLiveEvent;
    }


    // Отпускание пальца
    public void onItemTouchedUp(CloudItem cloudItem) {
        mItemTouchUpSingleLiveEvent.setValue(cloudItem);
        mItemTouchEventsSingleLiveEvent.setValue(ItemTouchEvent.UP(cloudItem));
    }

    public LiveData<CloudItem> getItemTouchUpEvents() {
        return mItemTouchUpSingleLiveEvent;
    }


    // Движение пальца
    public void onItemTouchMove(CloudItem cloudItem) {
        mItemTouchMoveSingleLiveEvent.setValue(cloudItem);
        mItemTouchEventsSingleLiveEvent.setValue(ItemTouchEvent.MOVE(cloudItem));
    }

    public LiveData<CloudItem> getItemTouchMoveEvents() {
        return mItemTouchMoveSingleLiveEvent;
    }

}
