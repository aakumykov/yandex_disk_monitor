package com.github.aakumykov.yandex_disk_monitor.aa_new_tree.image_view_fragment.pager_recyclerview.item_view_type_detectors;

import com.github.aakumykov.yandex_disk_monitor.aa_new_tree.image_view_fragment.pager_recyclerview.ItemViewType;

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
