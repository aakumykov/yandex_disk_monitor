package com.github.aakumykov.yandex_disk_monitor.view_model.interaction;

import static com.github.aakumykov.argument_utils.ArgumentUtils.checkNotNull;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.other.SingleLiveEvent;

public class InteractionViewModel extends ViewModel {

    private final SingleLiveEvent<CloudItem> mClicksSingleLiveEvent = new SingleLiveEvent<>();


    public LiveData<CloudItem> getClicks() {
        return mClicksSingleLiveEvent;
    }

    public void sendClick(@NonNull CloudItem cloudItem) {
        checkNotNull(cloudItem);
        mClicksSingleLiveEvent.setValue(cloudItem);
    }
}
