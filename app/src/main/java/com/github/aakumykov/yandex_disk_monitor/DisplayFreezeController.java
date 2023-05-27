package com.github.aakumykov.yandex_disk_monitor;

import androidx.annotation.Nullable;

import com.github.aakumykov.yandex_disk_monitor.interfaces.ScrollStoppableLayoutManager;
import com.github.aakumykov.yandex_disk_monitor.interfaces.SwipeRefreshView;

public class DisplayFreezeController {

    @Nullable private ScrollStoppableLayoutManager mScrollStoppableLayoutManager;
    @Nullable private SwipeRefreshView mSwipeRefreshView;


    public void attach(SwipeRefreshView swipeRefreshView, ScrollStoppableLayoutManager scrollStoppableLayoutManager) {
        mSwipeRefreshView = swipeRefreshView;
        mScrollStoppableLayoutManager = scrollStoppableLayoutManager;
    }

    public void detach() {
        mSwipeRefreshView = null;
        mScrollStoppableLayoutManager = null;
    }


    public void freezeView() {
        disableSwipeRefresh();
        disableRecyclerView();
    }

    public void unfreezeView() {
        enableSwipeRefresh();
        enableRecyclerView();
    }


    private void disableRecyclerView() {
        if (null != mScrollStoppableLayoutManager)
            mScrollStoppableLayoutManager.disableScroll();
    }

    private void enableRecyclerView() {
        if (null != mScrollStoppableLayoutManager)
            mScrollStoppableLayoutManager.enableScroll();
    }


    private void disableSwipeRefresh() {
        if (null != mSwipeRefreshView) {
            mSwipeRefreshView.disableSwipeRefresh();
            mSwipeRefreshView.setRefreshing(false);
        }
    }

    private void enableSwipeRefresh() {
        if (null != mSwipeRefreshView)
            mSwipeRefreshView.enableSwipeRefresh();
    }

}
