package com.github.aakumykov.yandex_disk_monitor.pager_recyclerview.item_view_type_detector;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.ItemType;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

import javax.inject.Inject;

public class ItemViewTypeDetectorFactory {

    private final ImageViewTypeDetector mImageViewTypeDetector;
    private final VideoViewTypeDetector mVideoViewTypeDetector;

    @Inject
    public ItemViewTypeDetectorFactory(ImageViewTypeDetector imageViewTypeDetector,
                                       VideoViewTypeDetector videoViewTypeDetector) {
        mImageViewTypeDetector = imageViewTypeDetector;
        mVideoViewTypeDetector = videoViewTypeDetector;
    }

    public ItemViewTypeDetector viewTypeDetectorFor(@NonNull CloudItem cloudItem) {

        final ItemType itemType = cloudItem.itemType;

        if (ItemType.IMAGE.equals(itemType))
            return mImageViewTypeDetector;
        else if (ItemType.VIDEO.equals(itemType))
            return mVideoViewTypeDetector;
        else
            throw new IllegalArgumentException("Неизвестный тип элемента: "+cloudItem);
    }
}
