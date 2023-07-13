package com.github.aakumykov.yandex_disk_monitor.item_view.view_holders_new.image;

import android.view.View;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.enums.OpState;
import com.github.aakumykov.yandex_disk_monitor.item_view.pager_recyclerview.ItemClickCallback;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders_new.PreviewAndBusyViewHolder;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.ImageDownloadingStarter;

public class ImageBusyViewHolder extends PreviewAndBusyViewHolder {

    private final ImageDownloadingStarter mImageDownloadingStarter;

    public ImageBusyViewHolder(@NonNull View itemView, @NonNull ItemClickCallback itemClickCallback,
                               ImageDownloadingStarter imageDownloadingStarter) {
        super(itemView, itemClickCallback);
        mImageDownloadingStarter = imageDownloadingStarter;
    }

    @Override
    public void fill(@NonNull CloudItem cloudItem) {
        super.fill(cloudItem);

        if (!OpState.isBusy(cloudItem.getImageState()))
            mImageDownloadingStarter.loadImageFor(cloudItem);
    }
}
