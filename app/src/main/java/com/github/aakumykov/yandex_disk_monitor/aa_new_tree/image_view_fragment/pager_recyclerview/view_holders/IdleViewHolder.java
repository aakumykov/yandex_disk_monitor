package com.github.aakumykov.yandex_disk_monitor.aa_new_tree.image_view_fragment.pager_recyclerview.view_holders;

import android.view.View;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.aa_new_tree.image_view_fragment.pager_recyclerview.view_holders.callbacks.ViewHolderCallback;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public class IdleViewHolder extends ItemViewHolder {

    public IdleViewHolder(@NonNull View view, ViewHolderCallback callback) {
        super(view, callback);
    }

    @Override
    public void fill(CloudItem cloudItem) {
        super.fill(cloudItem);
    }

    @Override
    public void prepare(@NonNull CloudItem cloudItem) {

    }

    @Override
    public void release(@NonNull CloudItem cloudItem) {

    }
}
