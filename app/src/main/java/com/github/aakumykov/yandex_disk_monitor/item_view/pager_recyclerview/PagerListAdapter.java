package com.github.aakumykov.yandex_disk_monitor.item_view.pager_recyclerview;

import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;

import com.github.aakumykov.yandex_disk_monitor.item_view.ItemViewHolderFactory;
import com.github.aakumykov.yandex_disk_monitor.item_view.pager_recyclerview.item_view_type_detector.ItemViewTypeDetectorFactory;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders.ItemViewHolder;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public class PagerListAdapter extends ListAdapter<CloudItem, ItemViewHolder> {

    private final ItemViewHolderFactory mItemViewHolderFactory;
    private final ItemViewTypeDetectorFactory mItemViewTypeDetectorFactory;

    public PagerListAdapter(@NonNull DiffUtil.ItemCallback<CloudItem> diffCallback,
                            ItemViewHolderFactory itemViewHolderFactory,
                            ItemViewTypeDetectorFactory itemViewTypeDetectorFactory) {
        super(diffCallback);
        mItemViewHolderFactory = itemViewHolderFactory;
        mItemViewTypeDetectorFactory = itemViewTypeDetectorFactory;
    }

    @NonNull @Override
    public ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return mItemViewHolderFactory.createViewHolder(viewType, parent);
    }

    @Override
    public int getItemViewType(int position) {
        final CloudItem cloudItem = getItem(position);
        return mItemViewTypeDetectorFactory.viewTypeDetectorFor(cloudItem).getItemViewType(cloudItem);
    }

    @Override
    public void onBindViewHolder(@NonNull ItemViewHolder holder, int position) {
        final CloudItem cloudItem = getItem(position);

        holder.fillWithCloudItem(cloudItem);

        /*holder.mainIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (null != mItemClickCallback)
                    mItemClickCallback.onItemClicked(holder.itemView, cloudItem);
            }
        });*/
    }


    @Override
    public void onViewRecycled(@NonNull ItemViewHolder holder) {
        super.onViewRecycled(holder);
        holder.release();
    }


    @Override
    public void onViewAttachedToWindow(@NonNull ItemViewHolder holder) {
        super.onViewAttachedToWindow(holder);
    }


    @Override
    public void onViewDetachedFromWindow(@NonNull ItemViewHolder holder) {
        super.onViewDetachedFromWindow(holder);
    }
}
