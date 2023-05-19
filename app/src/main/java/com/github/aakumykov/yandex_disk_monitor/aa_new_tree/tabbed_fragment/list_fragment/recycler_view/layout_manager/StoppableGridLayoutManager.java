package com.github.aakumykov.yandex_disk_monitor.aa_new_tree.tabbed_fragment.list_fragment.recycler_view.layout_manager;

import android.content.Context;

import androidx.recyclerview.widget.GridLayoutManager;

import com.github.aakumykov.yandex_disk_monitor.interfaces.ScrollStoppableLayoutManager;

public class StoppableGridLayoutManager extends GridLayoutManager implements ScrollStoppableLayoutManager {

    private boolean mCanScrollVertically = true;

    public StoppableGridLayoutManager(Context context, int spanCount) {
        super(context, spanCount);
    }

    @Override
    public boolean canScrollVertically() {
        return mCanScrollVertically;
    }

    @Override
    public void disableScroll() {
        mCanScrollVertically = false;
    }

    @Override
    public void enableScroll() {
        mCanScrollVertically = true;
    }
}
