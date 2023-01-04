package com.github.aakumykov.yandex_disk_monitor;

import com.github.aakumykov.yandex_disk_monitor.databinding.FragmentList2Binding;
import com.github.aakumykov.yandex_disk_monitor.interfaces.ScrollStoppableLayoutManager;

public class DisplayFreezeController {

    private final ScrollStoppableLayoutManager mScrollStoppableLayoutManager;
    private final FragmentList2Binding mBinding;

    public DisplayFreezeController(FragmentList2Binding binding, ScrollStoppableLayoutManager scrollStoppableLayoutManager) {
        mScrollStoppableLayoutManager = scrollStoppableLayoutManager;
        mBinding = binding;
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
        mScrollStoppableLayoutManager.disableScroll();
    }

    private void enableRecyclerView() {
        mScrollStoppableLayoutManager.enableScroll();
    }


    private void disableSwipeRefresh() {
        mBinding.swipeRefreshLayout.setEnabled(false);
        mBinding.swipeRefreshLayout.setRefreshing(false);
    }

    private void enableSwipeRefresh() {
        mBinding.swipeRefreshLayout.setEnabled(true);
    }
}
