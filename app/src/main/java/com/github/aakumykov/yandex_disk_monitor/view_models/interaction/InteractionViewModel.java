package com.github.aakumykov.yandex_disk_monitor.view_models.interaction;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class InteractionViewModel extends ViewModel {

    private final MutableLiveData<Boolean> mIsPageInTransitionMutableLiveData =
            new MutableLiveData<>();

    public LiveData<Boolean> getIsPageInTransition() {
        return mIsPageInTransitionMutableLiveData;
    }

    public void setPageIsInTransition(Boolean aBoolean) {
        mIsPageInTransitionMutableLiveData.setValue(aBoolean);
    }
}
