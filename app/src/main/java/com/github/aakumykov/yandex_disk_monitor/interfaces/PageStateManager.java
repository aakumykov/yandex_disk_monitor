package com.github.aakumykov.yandex_disk_monitor.interfaces;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.basics.page_view_state.PageState;

public interface PageStateManager {

    void setPageState(@NonNull PageState pageState);
}
