package com.github.aakumykov.yandex_disk_monitor.interfaces;

public interface SwipeRefreshView {
    void enableSwipeRefresh();
    void disableSwipeRefresh();
    void setRefreshing(boolean isActive);
}
