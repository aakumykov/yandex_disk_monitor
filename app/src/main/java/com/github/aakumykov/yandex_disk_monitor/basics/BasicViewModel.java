package com.github.aakumykov.yandex_disk_monitor.basics;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.github.aakumykov.yandex_disk_monitor.basics.page_view_state.ErrorPageState;
import com.github.aakumykov.yandex_disk_monitor.basics.page_view_state.IdlePageState;
import com.github.aakumykov.yandex_disk_monitor.basics.page_view_state.PageState;
import com.github.aakumykov.yandex_disk_monitor.basics.page_view_state.ProgressPageState;
import com.github.aakumykov.yandex_disk_monitor.interfaces.PageStateManager;
import com.github.aakumykov.yandex_disk_monitor.interfaces.TextMessage;
import com.github.aakumykov.yandex_disk_monitor.other.SingleLiveEvent;

public class BasicViewModel extends ViewModel implements PageStateManager {

    private final MutableLiveData<PageState> mPageStateMutableLiveData = new MutableLiveData<>(new IdlePageState());
    private final SingleLiveEvent<TextMessage> mMessageSingleLiveEvent = new SingleLiveEvent<>();


    public LiveData<PageState> getPageState() {
        return mPageStateMutableLiveData;
    }

    public LiveData<TextMessage> getMessageEvent() {
        return mMessageSingleLiveEvent;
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


    protected void sendMessageEvent(TextMessage textMessage) {
        mMessageSingleLiveEvent.setValue(textMessage);
    }


    @Override
    public void setPageState(@NonNull PageState viewState) {
        mPageStateMutableLiveData.postValue(viewState);
    }
}
