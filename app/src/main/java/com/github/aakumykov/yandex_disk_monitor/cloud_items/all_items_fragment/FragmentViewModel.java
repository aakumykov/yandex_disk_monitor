package com.github.aakumykov.yandex_disk_monitor.cloud_items.all_items_fragment;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.github.aakumykov.yandex_disk_monitor.cloud_items.room.entities.CloudItem;

import java.util.List;

public class FragmentViewModel extends ViewModel {

    private final MutableLiveData<List<CloudItem>> mListMutableLiveData = new MutableLiveData<>();

    public LiveData<List<CloudItem>> getList() {
        return mListMutableLiveData;
    }
}
