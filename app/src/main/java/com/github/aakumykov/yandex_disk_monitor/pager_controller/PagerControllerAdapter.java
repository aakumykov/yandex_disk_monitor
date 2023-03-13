package com.github.aakumykov.yandex_disk_monitor.pager_controller;

import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;

import com.github.aakumykov.yandex_disk_monitor.enums.OpState;
import com.github.aakumykov.yandex_disk_monitor.item_view.ItemViewHolderFactory;
import com.github.aakumykov.yandex_disk_monitor.item_view.ItemViewType;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders.ItemViewHolder;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

import java.util.List;
import java.util.stream.Collectors;

class PagerControllerAdapter extends ListAdapter<CloudItem, ItemViewHolder> {

    private static final String TAG = PagerControllerAdapter.class.getSimpleName();
    private final ItemViewHolderFactory mItemViewHolderFactory;


    protected PagerControllerAdapter(@NonNull DiffUtil.ItemCallback<CloudItem> diffCallback,
                                     ItemViewHolderFactory itemViewHolderFactory) {
        super(diffCallback);
        mItemViewHolderFactory = itemViewHolderFactory;
    }


    @NonNull @Override
    public ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return mItemViewHolderFactory.createViewHolder(viewType, parent);
    }

    @Override
    public void onBindViewHolder(@NonNull ItemViewHolder holder, int position) {
        final CloudItem cloudItem = getItem(position);
        holder.fill(cloudItem);
    }

    @Override
    public int getItemViewType(int position) {

        final CloudItem cloudItem = getItem(position);
        final OpState imageState = cloudItem.getImageState();
        final OpState downloadLinkState = cloudItem.getDownloadLinkState();

        if (cloudItem.isVideo() && OpState.isSuccess(downloadLinkState))
            return ItemViewType.VIDEO;

        if (OpState.isSuccess(imageState) && OpState.isSuccess(downloadLinkState))
                return ItemViewType.IMAGE;


        switch (imageState) {
            case IDLE:
            case BUSY:
                // У "картинки" только три состояния: загружается, есть, ошибка.
                return ItemViewType.BUSY;
            case SUCCESS:
                throw new RuntimeException("ImageState == SUCCESS не должен обрабатываться в этом месте.");
            case ERROR:
                return ItemViewType.ERROR;
            default:
                return super.getItemViewType(position);
        }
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
