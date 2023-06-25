package com.github.aakumykov.yandex_disk_monitor;

import com.github.aakumykov.yandex_disk_monitor.utils.AgeUtils;

public class UpdateCheckConfig {

    private final boolean mIsEnabled;
    private final int mCheckInterval;
    private final String mNewItemsMaxAge;

    public UpdateCheckConfig(boolean isEnabled, int checkInterval, String newItemsMaxAge) {
        mIsEnabled = isEnabled;
        mCheckInterval = checkInterval;
        mNewItemsMaxAge = newItemsMaxAge;
    }

    public boolean isEnabled() {
        return mIsEnabled;
    }

    public int getCheckInterval() {
        return mCheckInterval;
    }

    public long getNewItemsMaxAge() {
        return AgeUtils.age2long(mNewItemsMaxAge);
    }
}
