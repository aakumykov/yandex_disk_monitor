package com.github.aakumykov.yandex_disk_monitor.item_view.pager_recyclerview;

import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;

import com.github.aakumykov.yandex_disk_monitor.item_view.ItemViewHolderFactory;
import com.github.aakumykov.yandex_disk_monitor.item_view.ItemViewHolderFactoryNew;
import com.github.aakumykov.yandex_disk_monitor.item_view.pager_recyclerview.item_view_type_detector.ItemViewTypeDetectorFactory;
import com.github.aakumykov.yandex_disk_monitor.item_view.pager_recyclerview.item_view_type_detector.ItemViewTypeDetectorNew;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders_new.BasicViewHolder;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public class PagerListAdapter extends ListAdapter<CloudItem, BasicViewHolder> {

    private final ItemViewHolderFactory mItemViewHolderFactory;
    @Deprecated private final ItemViewTypeDetectorFactory mItemViewTypeDetectorFactory;
    private final ItemViewHolderFactoryNew mItemViewHolderFactoryNew;
    private final ItemViewTypeDetectorNew mItemViewTypeDetectorNew;

    public PagerListAdapter(@NonNull DiffUtil.ItemCallback<CloudItem> diffCallback,
                            ItemViewTypeDetectorNew itemViewTypeDetectorNew,
                            ItemViewHolderFactory itemViewHolderFactory,
                            ItemViewHolderFactoryNew itemViewHolderFactoryNew,
                            ItemViewTypeDetectorFactory itemViewTypeDetectorFactory) {
        super(diffCallback);
        mItemViewTypeDetectorNew = itemViewTypeDetectorNew;
        mItemViewHolderFactory = itemViewHolderFactory;
        mItemViewHolderFactoryNew = itemViewHolderFactoryNew;
        mItemViewTypeDetectorFactory = itemViewTypeDetectorFactory;
    }

    @Override
    public int getItemViewType(int position) {
        return mItemViewTypeDetectorNew.getItemViewType(getItem(position));
    }

    @NonNull @Override
    public BasicViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return mItemViewHolderFactoryNew.createViewHolder(viewType, parent);
    }

    @Override
    public void onBindViewHolder(@NonNull BasicViewHolder holder, int position) {
        final CloudItem cloudItem = getItem(position);
        holder.fill(cloudItem);
    }


    @Override
    public void onViewRecycled(@NonNull BasicViewHolder holder) {
        super.onViewRecycled(holder);
//        holder.release();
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
