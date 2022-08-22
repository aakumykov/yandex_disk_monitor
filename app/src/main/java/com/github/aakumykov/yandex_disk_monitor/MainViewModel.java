package com.github.aakumykov.yandex_disk_monitor;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.List;

public class MainViewModel extends ViewModel {

    private final MutableLiveData<List<DiskItem>> mListMutableLiveData =
            new MutableLiveData<>();

    public LiveData<List<DiskItem>> getList() {
        return mListMutableLiveData;
    }


}
