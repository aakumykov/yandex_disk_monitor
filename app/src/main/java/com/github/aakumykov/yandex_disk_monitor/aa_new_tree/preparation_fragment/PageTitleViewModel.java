package com.github.aakumykov.yandex_disk_monitor.aa_new_tree.preparation_fragment;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class PageTitleViewModel extends ViewModel {

    private final MutableLiveData<String> mPageTitleMutableLiveData = new MutableLiveData<>();

    public LiveData<String> getPageTitle() {
        return mPageTitleMutableLiveData;
    }

    public void setPageTitle(String title) {
        mPageTitleMutableLiveData.postValue(title);
    }
}
