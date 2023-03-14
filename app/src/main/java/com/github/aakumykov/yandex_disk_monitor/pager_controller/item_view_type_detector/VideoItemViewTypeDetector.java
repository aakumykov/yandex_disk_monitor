package com.github.aakumykov.yandex_disk_monitor.pager_controller.item_view_type_detector;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.ItemType;
import com.github.aakumykov.yandex_disk_monitor.item_view.ItemViewType;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public class VideoItemViewTypeDetector extends ItemViewTypeDetector {

    @Override
    public int getItemViewType(@NonNull CloudItem cloudItem) {
        if (ItemType.VIDEO.equals(cloudItem.itemType))
            return ItemViewType.VIDEO;
        else
            return super.getItemViewType(cloudItem);
    }

    @Override
    protected boolean isError(CloudItem cloudItem) {
        return false;
    }

    @Override
    protected boolean isBusy(CloudItem cloudItem) {
        return false;
    }
}
