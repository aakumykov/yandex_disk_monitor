package com.github.aakumykov.yandex_disk_monitor;

import androidx.annotation.Nullable;

import java.util.Date;

public class TimeHolder {

    @Nullable private static TimeHolder sOurInstance;
    private long mTime;

    public static synchronized TimeHolder getInstance() {
        if (null == sOurInstance)
            sOurInstance = new TimeHolder();
        return sOurInstance;
    }

    private TimeHolder() {}

    public void storeCurrentTime() {
        mTime = new Date().getTime();
    }

    public long getTime() {
        return mTime;
    }
}
