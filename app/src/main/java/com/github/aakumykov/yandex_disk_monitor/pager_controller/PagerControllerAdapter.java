package com.github.aakumykov.yandex_disk_monitor.pager_controller;

import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.github.aakumykov.yandex_disk_monitor.enums.OpState;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.pager_controller.view_holders.ItemViewHolder;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

class PagerControllerAdapter extends RecyclerView.Adapter<ItemViewHolder> {

    private final List<CloudItem> mInternalList = new ArrayList<>();
    private final ItemViewHolderFactory mItemViewHolderFactory;

    PagerControllerAdapter(ItemViewHolderFactory itemViewHolderFactory) {
        mItemViewHolderFactory = itemViewHolderFactory;
    }


    @NonNull @Override
    public ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return mItemViewHolderFactory.createViewHolder(viewType, parent);
    }

    @Override
    public void onBindViewHolder(@NonNull ItemViewHolder holder, int position) {
        final CloudItem cloudItem = mInternalList.get(position);
        holder.fill(cloudItem);
    }

    @Override
    public int getItemCount() {
        return mInternalList.size();
    }

    @Override
    public int getItemViewType(int position) {

        final CloudItem cloudItem = mInternalList.get(position);
        final OpState imageState = cloudItem.getImageState();
        final OpState downloadLinkState = cloudItem.getDownloadLinkState();

        if (OpState.isSuccess(imageState) && OpState.isSuccess(downloadLinkState))
            return ItemViewType.SUCCESS;

//        if (OpState.IDLE)

        if (OpState.BUSY.equals(downloadLinkState))
            return ItemViewType.BUSY;

        switch (imageState) {
            case IDLE:
                return ItemViewType.IDLE;
            case BUSY:
                return ItemViewType.BUSY;
            case SUCCESS:
                return ItemViewType.SUCCESS;
            case ERROR:
                return ItemViewType.ERROR;
            default:
                return super.getItemViewType(position);
        }
    }

    public void setList(final List<CloudItem> newList) {
        mInternalList.clear();
        mInternalList.addAll(newList);
        notifyDataSetChanged();
    }

    public int getItemPosition(String itemId) {
        List<CloudItem> filteredList = mInternalList.stream().filter(item -> item.id.equals(itemId)).collect(Collectors.toList());
        if (filteredList.size() == 1)
            return mInternalList.indexOf(filteredList.get(0));
        else if (filteredList.size() > 1)
            throw new IllegalStateException("В списке найдено больше 1 элемента ("+filteredList.size()+") с id = "+itemId);
        else
            return -1;
    }

    public CloudItem getItemAtPosition(int position) {
        return mInternalList.get(position);
    }

    public void updateItem(@NonNull CloudItem cloudItem) {
        final int position = positionOf(cloudItem);
        mInternalList.set(position, cloudItem);
        notifyItemChanged(position);
    }

    // TODO: сделать поиск по половинкам
    private int positionOf(CloudItem searchedCloudItem) {
        CloudItem cloudItem;
        for (int i=0; i<mInternalList.size(); i++) {
            cloudItem = mInternalList.get(i);
            if (cloudItem.id.equals(searchedCloudItem.id))
                return i;
        }
        return -1;
    }
}
