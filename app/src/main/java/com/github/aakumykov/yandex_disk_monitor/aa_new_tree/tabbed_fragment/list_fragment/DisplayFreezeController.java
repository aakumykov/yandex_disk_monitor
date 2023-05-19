package com.github.aakumykov.yandex_disk_monitor.aa_new_tree.tabbed_fragment.list_fragment;

import androidx.annotation.Nullable;

import com.github.aakumykov.yandex_disk_monitor.aa_new_tree.tabbed_fragment.list_fragment.recycler_view.layout_manager.StoppableGridLayoutManager;
import com.github.aakumykov.yandex_disk_monitor.databinding.FragmentList2Binding;
import com.github.aakumykov.yandex_disk_monitor.interfaces.ScrollStoppableLayoutManager;

public class DisplayFreezeController {

    @Nullable private ScrollStoppableLayoutManager mScrollStoppableLayoutManager;
    @Nullable private FragmentList2Binding mBinding;


    public void attach(FragmentList2Binding binding, StoppableGridLayoutManager stoppableGridLayoutManager) {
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
