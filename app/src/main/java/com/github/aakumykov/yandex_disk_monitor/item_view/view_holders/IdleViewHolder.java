package com.github.aakumykov.yandex_disk_monitor.item_view.view_holders;

import android.view.View;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.item_view.pager_recyclerview.ItemClickCallback;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public class IdleViewHolder extends ItemViewHolder {

    public IdleViewHolder(@NonNull View view, @NonNull ItemClickCallback itemClickCallback) {
        super(view, itemClickCallback);
    }

    @Override
    public void fillWithCloudItem(CloudItem cloudItem) {
        super.fillWithCloudItem(cloudItem);
    }

    @Override
    public void prepareForViewing(@NonNull CloudItem cloudItem) {

    }

    @Override
    public void releaseFromViewing(@NonNull CloudItem cloudItem) {

    }

    @Override
    public void release() {

    }
}
