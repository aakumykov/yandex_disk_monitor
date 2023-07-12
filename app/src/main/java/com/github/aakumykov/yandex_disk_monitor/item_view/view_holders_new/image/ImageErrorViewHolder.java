package com.github.aakumykov.yandex_disk_monitor.item_view.view_holders_new.image;

import android.view.View;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.item_view.pager_recyclerview.ItemClickCallback;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders_new.ErrorViewHolder;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public class ImageErrorViewHolder extends ErrorViewHolder {

    public ImageErrorViewHolder(@NonNull View itemView, @NonNull ItemClickCallback itemClickCallback) {
        super(itemView, itemClickCallback);
    }

    @Override
    public void fill(@NonNull CloudItem cloudItem) {
        super.fill(cloudItem);
    }
}
