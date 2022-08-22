package com.github.aakumykov.yandex_disk_monitor.main_activity;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.github.aakumykov.yandex_disk_monitor.model.DiskItem;

import java.util.List;

public class MainViewModel extends ViewModel {

    private final MutableLiveData<List<DiskItem>> mListMutableLiveData =
            new MutableLiveData<>();

    public LiveData<List<DiskItem>> getList() {
        return mListMutableLiveData;
    }


}
