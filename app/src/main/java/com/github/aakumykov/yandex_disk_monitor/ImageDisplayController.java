package com.github.aakumykov.yandex_disk_monitor;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.github.aakumykov.yandex_disk_monitor.enums.SortingMode;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;

import java.util.List;

public class ImageDisplayController {

    private RecyclerView mRecyclerView;
    private CloudItemsAdapter mCloudItemsAdapter;
    @Nullable private CloudItem mCurrentItem;

    public ImageDisplayController(RecyclerView recyclerView) {
        mRecyclerView = recyclerView;

        prepareRecyclerView();
    }

    public void release() {
        mRecyclerView = null;
    }


    private void prepareRecyclerView() {
        mCloudItemsAdapter = new CloudItemsAdapter();
        mRecyclerView.setAdapter(mCloudItemsAdapter);
    }

    public void setList(List<CloudItem> list) {
        mCloudItemsAdapter.setList(list);

    }

    public void showItem(CloudItem cloudItem) {
        mCurrentItem = cloudItem;
        mRecyclerView.setLayoutManager(new LinearLayoutManager(mRecyclerView.getContext()));
        scrollToCurrentItem();
    }

    private void scrollToCurrentItem() {
        mRecyclerView.scrollToPosition(mCloudItemsAdapter.positionOf(mCurrentItem));
    }
}
