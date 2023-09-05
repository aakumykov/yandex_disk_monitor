package com.github.aakumykov.yandex_disk_monitor.item_viewing.view_holders.panorama;

import android.view.View;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.item_viewing.pager_recyclerview.ItemClickCallback;
import com.github.aakumykov.yandex_disk_monitor.item_viewing.view_holders.BasicViewHolder;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public class PanoramaSuccessViewHolder extends BasicViewHolder {

    public PanoramaSuccessViewHolder(@NonNull View itemView, @NonNull ItemClickCallback itemClickCallback) {
        super(itemView, itemClickCallback);
    }

    @Override
    public void fillAfterBinding(@NonNull CloudItem cloudItem) {
        super.fillAfterBinding(cloudItem);
    }

    @Override
    public void prepareOnPageChange() {

    }

    @Override
    public void releaseOnPageChange() {

    }
}
