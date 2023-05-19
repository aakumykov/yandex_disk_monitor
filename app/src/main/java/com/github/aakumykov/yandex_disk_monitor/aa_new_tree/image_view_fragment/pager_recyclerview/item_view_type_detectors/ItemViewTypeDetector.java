package com.github.aakumykov.yandex_disk_monitor.aa_new_tree.image_view_fragment.pager_recyclerview.item_view_type_detectors;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.aa_new_tree.image_view_fragment.pager_recyclerview.ItemViewType;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public abstract class ItemViewTypeDetector {

    public int getItemViewType(@NonNull CloudItem cloudItem) {
        if (isBusy(cloudItem))
            return ItemViewType.BUSY;
        else if (isError(cloudItem))
            return ItemViewType.ERROR;
        else
            return getDefaultViewType();
    }


    protected abstract int getDefaultViewType();

    protected abstract boolean isError(@NonNull CloudItem cloudItem);

    protected abstract boolean isBusy(@NonNull CloudItem cloudItem);
}
