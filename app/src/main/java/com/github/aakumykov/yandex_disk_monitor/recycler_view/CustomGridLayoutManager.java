package com.github.aakumykov.yandex_disk_monitor.recycler_view;

import android.content.Context;

import androidx.recyclerview.widget.GridLayoutManager;

import com.github.aakumykov.yandex_disk_monitor.interfaces.ScrollStoppableLayoutManager;

public class CustomGridLayoutManager extends GridLayoutManager implements ScrollStoppableLayoutManager {

    private boolean mCanScrollVertically;
    private final boolean mCanScrollHorizontally = false;

    public CustomGridLayoutManager(Context context, int spanCount) {
        super(context, spanCount);
        mCanScrollVertically = true;
//        mCanScrollHorizontally = false;
    }


    @Override
    public boolean canScrollHorizontally() {
        return mCanScrollHorizontally;
    }

    @Override
    public boolean canScrollVertically() {
        return mCanScrollVertically;
    }

    @Override
    public void disableScroll() {
        mCanScrollVertically = false;
//        mCanScrollHorizontally = false;
    }

    @Override
    public void enableScroll() {
        mCanScrollVertically = true;
//        mCanScrollHorizontally = true;
    }
}
