package com.github.aakumykov.yandex_disk_monitor.item_view;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders.ItemViewHolder;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders.VideoViewHolder;

public class VideoViewHolderCreator extends ViewHolderCreator {

    public VideoViewHolderCreator(LayoutInflater layoutInflater, ViewHolderCallback viewHolderCallback) {
        super(layoutInflater, viewHolderCallback);
    }

    @Override
    public ItemViewHolder createSuccessViewHolder(ViewGroup parent) {
        return new VideoViewHolder(inflateLayout(R.layout.item_view_video, parent), mViewHolderCallback);
    }
}
