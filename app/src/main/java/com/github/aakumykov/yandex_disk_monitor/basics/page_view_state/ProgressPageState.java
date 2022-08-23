package com.github.aakumykov.yandex_disk_monitor.basics.page_view_state;

import androidx.annotation.StringRes;

public class ProgressPageState extends PageState {

    @StringRes private final int mMessageRes;

    public ProgressPageState(int messageRes) {
        super(Mode.PROGRESS);
        mMessageRes = messageRes;
    }

    public int getMsgId() {
        return mMessageRes;
    }
}
