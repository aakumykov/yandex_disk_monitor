package com.github.aakumykov.yandex_disk_monitor.aa_new_tree.image_view_fragment.pager_recyclerview.item_view_type_detectors;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.aa_new_tree.tabbed_fragment.list_fragment.recycler_view.item_types.ItemType;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

import javax.inject.Inject;

public class ItemViewTypeDetectorFactory {

    private final ImageViewTypeDetector mImageViewTypeDetector;
    private final SphericImageViewTypeDetector mSphericImageViewTypeDetector;
    private final VideoViewTypeDetector mVideoViewTypeDetector;

    @Inject
    public ItemViewTypeDetectorFactory(ImageViewTypeDetector imageViewTypeDetector,
                                       SphericImageViewTypeDetector sphericImageViewTypeDetector,
                                       VideoViewTypeDetector videoViewTypeDetector) {
        mImageViewTypeDetector = imageViewTypeDetector;
        mSphericImageViewTypeDetector = sphericImageViewTypeDetector;
        mVideoViewTypeDetector = videoViewTypeDetector;
    }

    public ItemViewTypeDetector viewTypeDetectorFor(@NonNull CloudItem cloudItem) {

        final ItemType itemType = cloudItem.itemType;

        if (ItemType.IMAGE.equals(itemType))
            return mImageViewTypeDetector;
        else if (ItemType.SPHERIC_IMAGE.equals(itemType))
            return mSphericImageViewTypeDetector;
        else if (ItemType.VIDEO.equals(itemType))
            return mVideoViewTypeDetector;
        else
            throw new IllegalArgumentException("Неизвестный тип элемента: "+cloudItem);
    }
}
