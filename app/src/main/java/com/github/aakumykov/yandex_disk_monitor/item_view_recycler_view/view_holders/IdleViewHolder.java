package com.github.aakumykov.yandex_disk_monitor.item_view_recycler_view.view_holders;

import android.view.View;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.item_view_recycler_view.ViewHolderCallback;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public class IdleViewHolder extends ItemViewHolder {

    public IdleViewHolder(@NonNull View view, ViewHolderCallback callback) {
        super(view, callback);
    }

    @Override
    public void setupWithCloudItem(CloudItem cloudItem) {
        super.setupWithCloudItem(cloudItem);
    }

    @Override
    public void prepare(@NonNull CloudItem cloudItem) {

    }

    @Override
    public void release(@NonNull CloudItem cloudItem) {

    }
}
