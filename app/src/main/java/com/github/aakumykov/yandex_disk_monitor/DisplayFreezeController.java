package com.github.aakumykov.yandex_disk_monitor;

import androidx.annotation.Nullable;

import com.github.aakumykov.yandex_disk_monitor.databinding.FragmentItemsGridBinding;
import com.github.aakumykov.yandex_disk_monitor.interfaces.ScrollStoppableLayoutManager;
import com.github.aakumykov.yandex_disk_monitor.items_grid_recycler_view.layout_manager.StoppableGridLayoutManager;

public class DisplayFreezeController {

    @Nullable private ScrollStoppableLayoutManager mScrollStoppableLayoutManager;
    @Nullable private FragmentItemsGridBinding mBinding;


    public void attach(FragmentItemsGridBinding binding, StoppableGridLayoutManager stoppableGridLayoutManager) {
        mBinding = binding;
        mScrollStoppableLayoutManager = stoppableGridLayoutManager;
    }

    public void detach() {
        mBinding = null;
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
        if (null != mBinding) {
            mBinding.swipeRefreshLayout.setEnabled(false);
            mBinding.swipeRefreshLayout.setRefreshing(false);
        }
    }

    private void enableSwipeRefresh() {
        if (null != mBinding)
            mBinding.swipeRefreshLayout.setEnabled(true);
    }

}
