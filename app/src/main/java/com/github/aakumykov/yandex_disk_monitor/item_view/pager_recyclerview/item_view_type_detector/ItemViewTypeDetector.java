package com.github.aakumykov.yandex_disk_monitor.item_view.pager_recyclerview.item_view_type_detector;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.item_view.ItemViewTypeOld;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public abstract class ItemViewTypeDetector {

    public int getItemViewType(@NonNull CloudItem cloudItem) {
        if (isBusy(cloudItem))
            return ItemViewTypeOld.BUSY.ordinal();
        else if (isError(cloudItem))
            return ItemViewTypeOld.ERROR.ordinal();
        else
            return getDefaultViewType();
    }


    protected abstract int getDefaultViewType();

    protected abstract boolean isError(@NonNull CloudItem cloudItem);

    protected abstract boolean isBusy(@NonNull CloudItem cloudItem);
}
