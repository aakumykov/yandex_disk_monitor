package com.github.aakumykov.yandex_disk_monitor.item_viewing.pager_recyclerview;

import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;

import com.github.aakumykov.yandex_disk_monitor.item_viewing.ItemViewHolderFactory;
import com.github.aakumykov.yandex_disk_monitor.item_viewing.view_holders.BasicViewHolder;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public class PagerAdapter extends ListAdapter<CloudItem, BasicViewHolder> {

    private final ItemViewHolderFactory mItemViewHolderFactory;
    private final ItemViewTypeDetector mItemViewTypeDetector;

    public PagerAdapter(@NonNull DiffUtil.ItemCallback<CloudItem> diffCallback,
                        ItemViewTypeDetector itemViewTypeDetector,
                        ItemViewHolderFactory itemViewHolderFactory) {
        super(diffCallback);
        mItemViewTypeDetector = itemViewTypeDetector;
        mItemViewHolderFactory = itemViewHolderFactory;
    }

    @Override
    public int getItemViewType(int position) {
        return mItemViewTypeDetector.getItemViewType(getItem(position));
    }

    @NonNull @Override
    public BasicViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return mItemViewHolderFactory.createViewHolder(viewType, parent);
    }

    @Override
    public void onBindViewHolder(@NonNull BasicViewHolder holder, int position) {
        holder.fillAfterBinding(getItem(position));
    }


    @Override
    public void onViewRecycled(@NonNull BasicViewHolder holder) {
        super.onViewRecycled(holder);
        holder.releaseOnPageChange();
    }


    @Override
    public void onViewAttachedToWindow(@NonNull BasicViewHolder holder) {
        super.onViewAttachedToWindow(holder);
    }


    @Override
    public void onViewDetachedFromWindow(@NonNull BasicViewHolder holder) {
        super.onViewDetachedFromWindow(holder);
    }
}
