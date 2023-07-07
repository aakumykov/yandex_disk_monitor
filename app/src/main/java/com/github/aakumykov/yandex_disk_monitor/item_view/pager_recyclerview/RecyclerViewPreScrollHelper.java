package com.github.aakumykov.yandex_disk_monitor.item_view.pager_recyclerview;

import androidx.recyclerview.widget.RecyclerView;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

import java.util.List;

public class RecyclerViewPreScrollHelper {

    private final RecyclerView mRecyclerView;
    private final RecyclerView.LayoutManager mLayoutManager;
    private final PagerListAdapter mPagerListAdapter;

    public RecyclerViewPreScrollHelper(RecyclerView recyclerView,
                                       RecyclerView.LayoutManager layoutManager,
                                       PagerListAdapter pagerListAdapter) {
        mRecyclerView = recyclerView;
        mLayoutManager = layoutManager;
        mPagerListAdapter = pagerListAdapter;

        mRecyclerView.setAdapter(mPagerListAdapter);
    }

    public void displayWithPreScroll(List<CloudItem> list, String offsetItemId) {
        mPagerListAdapter.submitList(list);
        mPagerListAdapter.notifyDataSetChanged();

        int position = mPagerListAdapter.findItemPosition(offsetItemId);
        mLayoutManager.scrollToPosition(position);

//        if (null == mRecyclerView.getLayoutManager())
            mRecyclerView.setLayoutManager(mLayoutManager);
    }

    public void displayFromBeginning(List<CloudItem> list) {
        mPagerListAdapter.submitList(list);
        mPagerListAdapter.notifyDataSetChanged();

//        if (null == mRecyclerView.getLayoutManager())
            mRecyclerView.setLayoutManager(mLayoutManager);
    }
}
