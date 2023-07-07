package com.github.aakumykov.yandex_disk_monitor.item_view_recycler_view.view_holders;

import android.view.View;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.item_view_recycler_view.pager_recyclerview.ItemClickCallback;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public class BusyViewHolder extends ItemViewHolder {

    public BusyViewHolder(@NonNull View view, @NonNull ItemClickCallback itemClickCallback) {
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

}
