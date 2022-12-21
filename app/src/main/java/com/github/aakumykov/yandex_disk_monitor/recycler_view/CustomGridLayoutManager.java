package com.github.aakumykov.yandex_disk_monitor.recycler_view;

import android.content.Context;
import android.util.AttributeSet;

import androidx.recyclerview.widget.GridLayoutManager;

import com.github.aakumykov.yandex_disk_monitor.interfaces.ScrollStoppableLayoutManager;

public class CustomGridLayoutManager extends GridLayoutManager implements ScrollStoppableLayoutManager {

    private boolean mCanScrollVertically = false;
    private boolean mCanScrollHorizontally = false;

    public CustomGridLayoutManager(Context context, int spanCount) {
        super(context, spanCount);
    }

    public CustomGridLayoutManager(Context context, int spanCount, int orientation, boolean reverseLayout) {
        super(context, spanCount, orientation, reverseLayout);
    }

    public CustomGridLayoutManager(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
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
        mCanScrollHorizontally = false;
        mCanScrollVertically = false;
    }

    @Override
    public void enableScroll() {
        mCanScrollHorizontally = true;
        mCanScrollVertically = true;
    }
}
