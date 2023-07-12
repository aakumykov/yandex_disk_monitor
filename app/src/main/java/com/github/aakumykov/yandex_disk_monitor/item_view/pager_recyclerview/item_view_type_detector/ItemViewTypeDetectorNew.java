package com.github.aakumykov.yandex_disk_monitor.item_view.pager_recyclerview.item_view_type_detector;

import android.util.Log;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.item_view.ItemViewTypeNew2;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public class ItemViewTypeDetectorNew {

    private static final String TAG = ItemViewTypeDetectorNew.class.getSimpleName();

    public int getItemViewType(@NonNull CloudItem cloudItem) {

        final boolean hasDownloadLink = cloudItem.hasDownloadLink();
        final boolean hasPreview = cloudItem.hasPreview();

        if (!hasDownloadLink && !hasPreview)
            return ItemViewTypeNew2.NOTHING.ordinal();

        if (hasPreview && !hasDownloadLink)
            return ItemViewTypeNew2.NO_DOWNLOAD_LINK.ordinal();

        if (!hasPreview)
            return ItemViewTypeNew2.NO_PREVIEW.ordinal();

        if (cloudItem.isImage())
            return imageViewType(cloudItem);
        else if (cloudItem.isVideo())
            return videoViewType(cloudItem);
        else if (cloudItem.isPanorama())
            return panoramaViewType(cloudItem);
        else {
            return unknownViewType(cloudItem);
        }
    }

    private int imageViewType(CloudItem cloudItem) {
        switch (cloudItem.getImageState()) {
            case IDLE:
            case BUSY:
                return ItemViewTypeNew2.IMAGE_BUSY.ordinal();
            case SUCCESS:
                return ItemViewTypeNew2.IMAGE_SUCCESS.ordinal();
            case ERROR:
                return ItemViewTypeNew2.IMAGE_ERROR.ordinal();
            default:
                return unknownViewType(cloudItem);
        }
    }

    private int videoViewType(CloudItem cloudItem) {
        switch (cloudItem.getVideoFileState()) {
            case IDLE:
            case BUSY:
                return ItemViewTypeNew2.VIDEO_BUSY.ordinal();
            case SUCCESS:
                return ItemViewTypeNew2.VIDEO_SUCCESS.ordinal();
            case ERROR:
                return ItemViewTypeNew2.VIDEO_ERROR.ordinal();
            default:
                return unknownViewType(cloudItem);
        }
    }

    private int panoramaViewType(CloudItem cloudItem) {
        switch (cloudItem.getImageState()) {
            case IDLE:
            case BUSY:
                return ItemViewTypeNew2.PANO_BUSY.ordinal();
            case SUCCESS:
                return ItemViewTypeNew2.PANO_SUCCESS.ordinal();
            case ERROR:
                return ItemViewTypeNew2.PANO_ERROR.ordinal();
            default:
                return unknownViewType(cloudItem);
        }
    }


    private int unknownViewType(CloudItem cloudItem) {
        Log.e(TAG, "getItemViewType(), !!! UNKNOWN "+cloudItem.itemType.name()+" ITEM TYPE !!! : "+cloudItem);
        return ItemViewTypeNew2.UNKNOWN.ordinal();
    }
}
