package com.github.aakumykov.yandex_disk_monitor;

import com.github.aakumykov.yandex_disk_monitor.utils.AgeUtils;

import org.checkerframework.checker.nullness.qual.NonNull;

public class UpdatesCheckPreference {

    private final boolean mIsEnabled;
    private final int mInterval;
    private final String mNewItemsMaxAge;

    public UpdatesCheckPreference(boolean isEnabled, int interval, String newItemsMaxAge) {
        this.mIsEnabled = isEnabled;
        this.mInterval = interval;
        this.mNewItemsMaxAge = newItemsMaxAge;
    }

    public boolean isEnabled() {
        return mIsEnabled;
    }

    public int getInterval() {
        return mInterval;
    }

    public long getNewItemsMaxAge() {
        return AgeUtils.age2long(mNewItemsMaxAge);
    }

    @Override @NonNull
    public String toString() {
        return "UpdatesCheckPreference{" +
                "mIsEnabled=" + mIsEnabled +
                ", mInterval=" + mInterval +
                ", mNewItemsMaxAge='" + mNewItemsMaxAge + '\'' +
                '}';
    }
}
