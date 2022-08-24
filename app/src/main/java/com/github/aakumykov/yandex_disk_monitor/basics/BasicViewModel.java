package com.github.aakumykov.yandex_disk_monitor.basics;

import androidx.annotation.StringRes;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.github.aakumykov.yandex_disk_monitor.basics.page_view_state.ErrorPageState;
import com.github.aakumykov.yandex_disk_monitor.basics.page_view_state.IdlePageState;
import com.github.aakumykov.yandex_disk_monitor.basics.page_view_state.PageState;
import com.github.aakumykov.yandex_disk_monitor.basics.page_view_state.ProgressPageState;

public class BasicViewModel extends ViewModel {

    private final MutableLiveData<PageState> mPageStateMutableLiveData = new MutableLiveData<>(new IdlePageState());


    public LiveData<PageState> getPageState() {
        return mPageStateMutableLiveData;
    }


    protected void setIdlePageState() {
        setPageState(new IdlePageState());
    }


    protected void setProgressPageState(@StringRes int messageRes) {
        setPageState(new ProgressPageState(messageRes));
    }

    protected void setProgressPageState(@StringRes int messageRes, String messageArgument) {
        setPageState(new ProgressPageState(messageRes, messageArgument));
    }


    protected void setErrorPageState(Throwable throwable) {
        setPageState(new ErrorPageState(throwable));
    }


    private void setPageState(PageState viewState) {
        mPageStateMutableLiveData.postValue(viewState);
    }
}
