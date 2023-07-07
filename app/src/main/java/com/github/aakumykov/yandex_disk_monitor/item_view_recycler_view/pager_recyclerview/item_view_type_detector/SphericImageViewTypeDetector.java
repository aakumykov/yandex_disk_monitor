package com.github.aakumykov.yandex_disk_monitor.item_view_recycler_view.pager_recyclerview.item_view_type_detector;

import com.github.aakumykov.yandex_disk_monitor.item_view_recycler_view.ItemViewType;

import javax.inject.Inject;

public class SphericImageViewTypeDetector extends ImageViewTypeDetector {

    @Inject
    public SphericImageViewTypeDetector() {
    }

    @Override
    protected int getDefaultViewType() {
        return ItemViewType.SPHERIC_IMAGE;
    }
}
