package com.github.aakumykov.yandex_disk_monitor.pager_controller;

import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;

import com.github.aakumykov.yandex_disk_monitor.item_view.ViewHolderCreatorsFactory;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders.ItemViewHolder;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.pager_controller.item_view_type_detector.ItemViewTypeDetectorFactory;

import java.util.List;
import java.util.stream.Collectors;

class PagerControllerAdapter extends ListAdapter<CloudItem, ItemViewHolder> {

    private static final String TAG = PagerControllerAdapter.class.getSimpleName();
    private final ViewHolderCreatorsFactory mViewHolderCreatorsFactory;
    private final ItemViewTypeDetectorFactory mItemViewTypeDetectorFactory;

    protected PagerControllerAdapter(@NonNull DiffUtil.ItemCallback<CloudItem> diffCallback,
                                     ItemViewTypeDetectorFactory viewTypeDetectorFactory,
                                     ViewHolderCreatorsFactory viewHolderCreatorsFactory) {
        super(diffCallback);
        mItemViewTypeDetectorFactory = viewTypeDetectorFactory;
        mViewHolderCreatorsFactory = viewHolderCreatorsFactory;
    }


    @NonNull @Override
    public ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return mViewHolderCreatorsFactory.getViewHolderCreator(viewType).createViewHolder(viewType, parent);
    }

    @Override
    public void onBindViewHolder(@NonNull ItemViewHolder holder, int position) {
        final CloudItem cloudItem = getItem(position);
        holder.fill(cloudItem);
    }

    @Override
    public int getItemViewType(int position) {
        final CloudItem cloudItem = getItem(position);
        return mItemViewTypeDetectorFactory.viewTypeDetectorFor(cloudItem).getItemViewType(cloudItem);
    }

    @Override
    public void onViewRecycled(@NonNull ItemViewHolder holder) {
        super.onViewRecycled(holder);
        holder.release();
    }

    public void setList(final List<CloudItem> newList) {
        submitList(newList);
    }

    public int getItemPosition(String itemId) {

        List<CloudItem> currentList = getCurrentList();
        List<CloudItem> filteredList = currentList.stream().filter(item -> item.id.equals(itemId)).collect(Collectors.toList());

        if (filteredList.size() == 1)
            return currentList.indexOf(filteredList.get(0));
        else if (filteredList.size() > 1)
            throw new IllegalStateException("В списке найдено больше 1 элемента ("+filteredList.size()+") с id = "+itemId);
        else
            return -1;
    }

    public CloudItem getItemAtPosition(int position) {
        return getItem(position);
    }
}
