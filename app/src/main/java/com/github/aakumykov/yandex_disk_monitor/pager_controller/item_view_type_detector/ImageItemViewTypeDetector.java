package com.github.aakumykov.yandex_disk_monitor.pager_controller.item_view_type_detector;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.ItemType;
import com.github.aakumykov.yandex_disk_monitor.enums.OpState;
import com.github.aakumykov.yandex_disk_monitor.item_view.ItemViewType;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public class ImageItemViewTypeDetector extends ItemViewTypeDetector {

    @Override
    public int getItemViewType(@NonNull CloudItem cloudItem) {
        if (ItemType.IMAGE.equals(cloudItem.itemType))
            return ItemViewType.IMAGE;
        else
            return super.getItemViewType(cloudItem);
    }

    @Override
    protected boolean isError(CloudItem cloudItem) {
        return OpState.isError(cloudItem.getImageState()) ||
                OpState.isError(cloudItem.getDownloadLinkState());
    }

    @Override
    protected boolean isBusy(CloudItem cloudItem) {
        return OpState.isBusy(cloudItem.getDownloadLinkState()) ||
                OpState.isBusy(cloudItem.getImageState());
    }

}
