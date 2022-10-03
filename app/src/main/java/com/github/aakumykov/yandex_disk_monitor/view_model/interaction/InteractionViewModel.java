package com.github.aakumykov.yandex_disk_monitor.view_model.interaction;

import static com.github.aakumykov.argument_utils.ArgumentUtils.checkNotNull;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.github.aakumykov.yandex_disk_monitor.enums.TabMode;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.other.SingleLiveEvent;

public class InteractionViewModel extends ViewModel {

    private final SingleLiveEvent<CloudItem> mItemClicksSingleLiveEvent = new SingleLiveEvent<>();
    private final MutableLiveData<TabMode> mTabModeMutableLiveData = new MutableLiveData<>();


    public LiveData<CloudItem> getItemClicks() {
        return mItemClicksSingleLiveEvent;
    }

    public void sendItemClick(@NonNull CloudItem cloudItem) {
        checkNotNull(cloudItem);
        mItemClicksSingleLiveEvent.setValue(cloudItem);
    }


    public LiveData<TabMode> getTabSwitch() {
        return mTabModeMutableLiveData;
    }

    public void showNewItems() {
        mTabModeMutableLiveData.postValue(TabMode.NEW_ITEMS);
    }
}
