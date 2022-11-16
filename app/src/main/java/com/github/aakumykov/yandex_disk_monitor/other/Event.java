package com.github.aakumykov.yandex_disk_monitor.other;

import androidx.annotation.Nullable;

import java.util.concurrent.atomic.AtomicBoolean;

public class Event<T> {

    private final T mPayload;
    private final AtomicBoolean mIsConsumed = new AtomicBoolean(false);

    public Event(T payload) {
        mPayload = payload;
    }

    @Nullable
    public T getIfNotConsumed() {
        if (!mIsConsumed.get()) {
            mIsConsumed.set(true);
            return mPayload;
        }
        return null;
    }

    @Nullable
    public T peek() {
        return mPayload;
    }
}
