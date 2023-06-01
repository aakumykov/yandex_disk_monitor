package com.github.aakumykov.yandex_disk_monitor.pager_recyclerview;

import android.util.Log;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;

import com.github.aakumykov.yandex_disk_monitor.item_view_recycler_view.ItemViewHolderFactory;
import com.github.aakumykov.yandex_disk_monitor.item_view_recycler_view.view_holders.ItemViewHolder;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.pager_recyclerview.item_view_type_detector.ItemViewTypeDetectorFactory;

import java.util.List;
import java.util.stream.Collectors;

public class PagerListAdapter extends ListAdapter<CloudItem, ItemViewHolder> {

    private static final String TAG = PagerListAdapter.class.getSimpleName();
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

        Log.d(TAG, "onBindViewHolder(), name: "+cloudItem.name);

        holder.fill(cloudItem);

        /*holder.mainIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (null != mItemClickCallback)
                    mItemClickCallback.onItemClicked(holder.itemView, cloudItem);
            }
        });*/
    }

    @Override
    public void onBindViewHolder(@NonNull ItemViewHolder holder, int position,
                                 @NonNull List<Object> payloads) {
        if (payloads.isEmpty())
            onBindViewHolder(holder, position);
        else {
            final CloudItem cloudItem = getItem(position);
            for (Object onePayload : payloads) {
                Log.d(TAG, "onBindViewHolder(), name: " + cloudItem.name+", payload:"+onePayload);
                holder.fill(getItem(position));
            }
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
