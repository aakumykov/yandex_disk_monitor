package com.github.aakumykov.yandex_disk_monitor.view_models;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.github.aakumykov.yandex_disk_monitor.enu.NavigationDirection;
import com.github.aakumykov.yandex_disk_monitor.other.SingleLiveEvent;

public class NavigationViewModel extends ViewModel {

    private final SingleLiveEvent<NavigationDirection> mNavigationDirectionSingleLiveEvent = new SingleLiveEvent<>();

    public LiveData<NavigationDirection> getNavigationDirectionEvents() {
        return mNavigationDirectionSingleLiveEvent;
    }

    public void navigateTo(NavigationDirection navigationDirection) {
        mNavigationDirectionSingleLiveEvent.setValue(navigationDirection);
    }
}
