package com.github.aakumykov.yandex_disk_monitor.pager_controller.view_holders;

import android.view.View;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.pager_controller.ViewHolderCallback;

public class IdleViewHolder extends ItemViewHolder {

    public IdleViewHolder(@NonNull View view, ViewHolderCallback callback) {
        super(view, callback);
    }

    @Override
    public void fill(CloudItem cloudItem) {
        super.fill(cloudItem);
    }
}
