package com.github.aakumykov.yandex_disk_monitor.item_view.view_holders;

import android.view.View;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.item_view.pager_recyclerview.ItemClickCallback;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.ImageDownloadingStarter;

public class BusyViewHolder extends ItemViewHolder {

    private ImageDownloadingStarter mImageDownloadingStarter;

    public BusyViewHolder(@NonNull View view,
                          @NonNull ItemClickCallback itemClickCallback,
                          ImageDownloadingStarter imageDownloadingStarter) {
        super(view, itemClickCallback);
    }

    @Override
    public void fillWithCloudItem(CloudItem cloudItem) {
        super.fillWithCloudItem(cloudItem);
    }

    @Override
    public void prepareForViewing(@NonNull CloudItem cloudItem) {

    }

    @Override
    public void releaseFromViewing(@NonNull CloudItem cloudItem) {

    }

    @Override
    public void release() {

    }

}
