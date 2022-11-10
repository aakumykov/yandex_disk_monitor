package com.github.aakumykov.yandex_disk_monitor.fetch_result;

import androidx.annotation.Nullable;

public class FetchResult<T> {

    private T mPayload;
    @Nullable private Throwable mError;

    public FetchResult(T payload) {
        mPayload = payload;
        mError = null;
    }

    public FetchResult(T payload, @Nullable Exception error) {
        mPayload = payload;
        mError = error;
    }

    public T getPayload() {
        return mPayload;
    }

    public boolean hasError() {
        return null != mError;
    }

    @Nullable
    public Throwable getError() {
        return mError;
    }

    public void setPayload(T payload) {
        mPayload = payload;
    }

    public void setError(@Nullable Throwable throwable) {
        mError = throwable;
    }
}
