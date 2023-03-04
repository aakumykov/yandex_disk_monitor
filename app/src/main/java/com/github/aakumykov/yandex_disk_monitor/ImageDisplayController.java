package com.github.aakumykov.yandex_disk_monitor;

import android.content.Context;

import androidx.annotation.Nullable;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.PagerSnapHelper;
import androidx.recyclerview.widget.RecyclerView;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

import java.util.List;

public class ImageDisplayController {

    private RecyclerView mRecyclerView;
    private Context mContext;
    private CloudItemsAdapter mCloudItemsAdapter;
    @Nullable private CloudItem mCurrentItem;

    public ImageDisplayController(RecyclerView recyclerView) {
        mRecyclerView = recyclerView;
        mContext = recyclerView.getContext();

        prepareRecyclerView();
    }

    public void release() {
        mRecyclerView = null;
        mContext = null;
    }


    private void prepareRecyclerView() {
        mCloudItemsAdapter = new CloudItemsAdapter();

        mRecyclerView.setAdapter(mCloudItemsAdapter);
        mRecyclerView.setLayoutManager(new LinearLayoutManager(mContext, RecyclerView.HORIZONTAL, false));
        mRecyclerView.addItemDecoration(new DividerItemDecoration(mContext, DividerItemDecoration.HORIZONTAL));
        mRecyclerView.addItemDecoration(new DividerItemDecoration(mContext, DividerItemDecoration.VERTICAL));

        PagerSnapHelper pagerSnapHelper = new PagerSnapHelper();
        pagerSnapHelper.attachToRecyclerView(mRecyclerView);
    }

    public void setList(List<CloudItem> list) {
        mCloudItemsAdapter.setList(list);

    }

    public void showItem(CloudItem cloudItem) {
        mCurrentItem = cloudItem;
        scrollToCurrentItem();
    }

    private void scrollToCurrentItem() {
        mRecyclerView.scrollToPosition(mCloudItemsAdapter.positionOf(mCurrentItem));
    }
}
