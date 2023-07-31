package com.github.aakumykov.yandex_disk_monitor.item_view.pager_recyclerview.item_view_type_detector;

import android.util.Log;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.config.ErrorCountConfig;
import com.github.aakumykov.yandex_disk_monitor.enums.OpState;
import com.github.aakumykov.yandex_disk_monitor.item_view.ItemViewType;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public class ItemViewTypeDetectorNew {

    private static final String TAG = ItemViewTypeDetectorNew.class.getSimpleName();

    public int getItemViewType(@NonNull CloudItem cloudItem) {

        final boolean previewError = OpState.isError(cloudItem.getPreviewState()) && cloudItem.getPreviewErrorCount() >= ErrorCountConfig.PREVIEW_ERROR_LIMIT;
        final boolean downloadLinkError = OpState.isError(cloudItem.getDownloadLinkState()) && cloudItem.getDownloadLinkErrorCount() >= ErrorCountConfig.DOWNLOAD_LINK_ERROR_LIMIT;


        if (previewError && downloadLinkError)
            return ItemViewType.PREVIEW_AND_DOWNLOAD_LINK_ERROR.ordinal();

        if (previewError)
            return ItemViewType.PREVIEW_ERROR.ordinal();

        if (downloadLinkError)
            return ItemViewType.DOWNLOAD_LINK_ERROR.ordinal();


        final boolean hasDownloadLink = cloudItem.hasDownloadLink();
        final boolean hasPreview = cloudItem.hasPreview();


        if (!hasDownloadLink && !hasPreview)
            return ItemViewType.NOTHING.ordinal();

        if (hasPreview && !hasDownloadLink)
            return ItemViewType.NO_DOWNLOAD_LINK.ordinal();

        if (!hasPreview)
            return ItemViewType.NO_PREVIEW.ordinal();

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
                return ItemViewType.IMAGE_IDLE.ordinal();
            case BUSY:
                return ItemViewType.IMAGE_BUSY.ordinal();
            case SUCCESS:
                return ItemViewType.IMAGE_SUCCESS.ordinal();
            case ERROR:
                return ItemViewType.IMAGE_ERROR.ordinal();
            default:
                return unknownViewType(cloudItem);
        }
    }

    private int videoViewType(CloudItem cloudItem) {
        switch (cloudItem.getVideoFileState()) {
            case IDLE:
            case BUSY:
                return ItemViewType.VIDEO_BUSY.ordinal();
            case SUCCESS:
                return ItemViewType.VIDEO_SUCCESS.ordinal();
            case ERROR:
                return ItemViewType.VIDEO_ERROR.ordinal();
            default:
                return unknownViewType(cloudItem);
        }
    }

    private int panoramaViewType(CloudItem cloudItem) {
        switch (cloudItem.getImageState()) {
            case IDLE:
            case BUSY:
                return ItemViewType.PANO_BUSY.ordinal();
            case SUCCESS:
                return ItemViewType.PANO_SUCCESS.ordinal();
            case ERROR:
                return ItemViewType.PANO_ERROR.ordinal();
            default:
                return unknownViewType(cloudItem);
        }
    }


    private int unknownViewType(CloudItem cloudItem) {
        Log.e(TAG, "getItemViewType(), !!! UNKNOWN "+cloudItem.itemType.name()+" ITEM TYPE !!! : "+cloudItem);
        return ItemViewType.UNKNOWN.ordinal();
    }
}
