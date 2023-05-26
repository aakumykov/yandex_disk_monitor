package com.github.aakumykov.yandex_disk_monitor.view_models;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.github.aakumykov.yandex_disk_monitor.enums.NavigationDirection;
import com.github.aakumykov.yandex_disk_monitor.other.SingleLiveEvent;

public class NavigationViewModel extends ViewModel {

    private final SingleLiveEvent<NavigationDirection> mNavigationDirectionSingleLiveEvent = new SingleLiveEvent<>();

    public LiveData<NavigationDirection> getNavigationEvents() {
        return mNavigationDirectionSingleLiveEvent;
    }

    public void navigateTo(NavigationDirection navigationDirection) {
        mNavigationDirectionSingleLiveEvent.setValue(navigationDirection);
    }
}
