package com.github.aakumykov.yandex_disk_monitor.pager_controller.view_holders;

import android.view.View;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.pager_controller.ViewHolderCallback;

public class BusyViewHolder extends ItemViewHolder {

    public BusyViewHolder(View view, ViewHolderCallback callback) {
        super(view, callback);
    }

    @Override
    public void fill(CloudItem cloudItem) {
        super.fill(cloudItem);
    }
}
