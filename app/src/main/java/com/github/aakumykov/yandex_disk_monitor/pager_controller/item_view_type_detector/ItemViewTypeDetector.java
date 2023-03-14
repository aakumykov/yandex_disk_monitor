package com.github.aakumykov.yandex_disk_monitor.pager_controller.item_view_type_detector;

import androidx.annotation.CallSuper;
import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.item_view.ItemViewType;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public abstract class ItemViewTypeDetector {

    @CallSuper
    public int getItemViewType(@NonNull CloudItem cloudItem) {
        if (isBusy(cloudItem)) {
            return ItemViewType.BUSY;
        }
        else if (isError(cloudItem)) {
            return ItemViewType.ERROR;
        }
        else {
            return ItemViewType.UNKNOWN;
        }
    }

    protected abstract boolean isError(CloudItem cloudItem);

    protected abstract boolean isBusy(CloudItem cloudItem);
}
