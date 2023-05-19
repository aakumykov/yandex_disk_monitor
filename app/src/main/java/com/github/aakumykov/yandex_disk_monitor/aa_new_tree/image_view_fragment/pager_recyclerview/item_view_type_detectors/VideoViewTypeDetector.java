package com.github.aakumykov.yandex_disk_monitor.aa_new_tree.image_view_fragment.pager_recyclerview.item_view_type_detectors;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.aa_new_tree.image_view_fragment.pager_recyclerview.ItemViewType;
import com.github.aakumykov.yandex_disk_monitor.enums.OpState;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.utils.EnumUtils;

import javax.inject.Inject;

//@ItemViewScope
public class VideoViewTypeDetector extends ItemViewTypeDetector {

    @Inject
    public VideoViewTypeDetector() {
    }

    @Override
    protected int getDefaultViewType() {
        return ItemViewType.VIDEO;
    }

    @Override
    protected boolean isError(@NonNull CloudItem cloudItem) {
        return OpState.isError(cloudItem.getDownloadLinkState());
    }

    @Override
    protected boolean isBusy(@NonNull CloudItem cloudItem) {

        final OpState downloadLinkState = cloudItem.getDownloadLinkState();

        switch (downloadLinkState) {
            case IDLE:
            case BUSY:
                return true;
            case SUCCESS:
            case ERROR:
                return false;
            default: {
                EnumUtils.throwUnknownValue(downloadLinkState);
                return false;
            }
        }
    }
}
