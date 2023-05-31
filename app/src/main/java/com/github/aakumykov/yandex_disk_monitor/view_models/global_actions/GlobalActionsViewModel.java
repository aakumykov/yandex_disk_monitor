package com.github.aakumykov.yandex_disk_monitor.view_models.global_actions;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.github.aakumykov.yandex_disk_monitor.other.SingleLiveEvent;

public class GlobalActionsViewModel extends ViewModel {

    private final SingleLiveEvent<GlobalAction> mGlobalActionSingleLiveEvent = new SingleLiveEvent<>();

    public LiveData<GlobalAction> getGlobalActions() {
        return mGlobalActionSingleLiveEvent;
    }

    public void sendGlobalAction(GlobalAction globalAction) {
        mGlobalActionSingleLiveEvent.setValue(globalAction);
    }
}
