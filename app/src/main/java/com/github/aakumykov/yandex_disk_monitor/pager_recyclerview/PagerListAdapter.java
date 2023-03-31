package com.github.aakumykov.yandex_disk_monitor.pager_recyclerview;

import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;

import com.github.aakumykov.yandex_disk_monitor.item_view.ItemViewHolderFactory;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders.ItemViewHolder;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders.VideoViewHolder;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.pager_recyclerview.item_view_type_detector.ItemViewTypeDetectorFactory;

import java.util.List;
import java.util.stream.Collectors;

public class PagerListAdapter extends ListAdapter<CloudItem, ItemViewHolder> {

    private final ItemViewHolderFactory mItemViewHolderFactory;
    private final ItemViewTypeDetectorFactory mItemViewTypeDetectorFactory;
    private final ItemClickCallback mItemClickCallback;

    public PagerListAdapter(@NonNull DiffUtil.ItemCallback<CloudItem> diffCallback,
                            ItemViewHolderFactory itemViewHolderFactory,
                            ItemViewTypeDetectorFactory itemViewTypeDetectorFactory,
                            ItemClickCallback itemClickCallback) {
        super(diffCallback);
        mItemViewHolderFactory = itemViewHolderFactory;
        mItemViewTypeDetectorFactory = itemViewTypeDetectorFactory;
        mItemClickCallback = itemClickCallback;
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
        holder.fill(cloudItem);

        if (cloudItem.isVideo()) {
            VideoViewHolder videoViewHolder = (VideoViewHolder) holder;
            videoViewHolder.getMainIcon().setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    mItemClickCallback.onItemClicked(holder.itemView, cloudItem);
                }
            });
        }
    }

    public int findItemPosition(String cloudItemId) {

        final List<CloudItem> currentList = getCurrentList();

        final List<CloudItem> filteredList = currentList.stream()
                .filter(item -> item.id.equals(cloudItemId))
                .collect(Collectors.toList());

        if (filteredList.size() == 1)
            return currentList.indexOf(filteredList.get(0));
        else if (filteredList.size() > 1)
            throw new IllegalStateException("В списке найдено больше 1 элемента ("+filteredList.size()+") с id = "+cloudItemId);
        else
            return -1;
    }
}
