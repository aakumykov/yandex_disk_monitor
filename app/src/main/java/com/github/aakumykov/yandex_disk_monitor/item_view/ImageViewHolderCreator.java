package com.github.aakumykov.yandex_disk_monitor.item_view;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders.ImageViewHolder;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders.ItemViewHolder;

public class ImageViewHolderCreator extends ViewHolderCreator {

    public ImageViewHolderCreator(LayoutInflater layoutInflater, ViewHolderCallback viewHolderCallback) {
        super(layoutInflater, viewHolderCallback);
    }

    @Override
    public ItemViewHolder createSuccessViewHolder(ViewGroup parent) {
        return new ImageViewHolder(inflateLayout(R.layout.item_view_image, parent), mViewHolderCallback);
    }
}
