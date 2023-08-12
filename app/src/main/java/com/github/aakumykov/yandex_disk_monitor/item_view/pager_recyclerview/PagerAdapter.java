package com.github.aakumykov.yandex_disk_monitor.item_view.pager_recyclerview;

import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;

import com.github.aakumykov.yandex_disk_monitor.item_view.ItemViewHolderFactoryNew;
import com.github.aakumykov.yandex_disk_monitor.item_view.pager_recyclerview.item_view_type_detector.ItemViewTypeDetectorNew;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders_new.BasicViewHolder;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public class PagerAdapter extends ListAdapter<CloudItem, BasicViewHolder> {

    private final ItemViewHolderFactoryNew mItemViewHolderFactoryNew;
    private final ItemViewTypeDetectorNew mItemViewTypeDetectorNew;

    public PagerAdapter(@NonNull DiffUtil.ItemCallback<CloudItem> diffCallback,
                        ItemViewTypeDetectorNew itemViewTypeDetectorNew,
                        ItemViewHolderFactoryNew itemViewHolderFactoryNew) {
        super(diffCallback);
        mItemViewTypeDetectorNew = itemViewTypeDetectorNew;
        mItemViewHolderFactoryNew = itemViewHolderFactoryNew;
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
        holder.fillAfterBinding(cloudItem);
    }


    @Override
    public void onViewRecycled(@NonNull BasicViewHolder holder) {
        super.onViewRecycled(holder);
        holder.releaseAsPage();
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
