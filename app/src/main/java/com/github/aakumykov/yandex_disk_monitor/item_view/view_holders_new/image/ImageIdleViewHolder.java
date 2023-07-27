package com.github.aakumykov.yandex_disk_monitor.item_view.view_holders_new.image;

import android.util.Log;
import android.view.View;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.item_view.pager_recyclerview.ItemClickCallback;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders_new.BasicViewHolder;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.ImageDownloadingStarter;

public class ImageIdleViewHolder extends BasicViewHolder {

    private static final String TAG = ImageIdleViewHolder.class.getSimpleName();
    private final ImageDownloadingStarter mImageDownloadingStarter;

    public ImageIdleViewHolder(@NonNull View itemView, @NonNull ItemClickCallback itemClickCallback,
                               ImageDownloadingStarter imageDownloadingStarter) {
        super(itemView, itemClickCallback);
        mImageDownloadingStarter = imageDownloadingStarter;
    }

    @Override
    public void fill(@NonNull CloudItem cloudItem) {
        super.fill(cloudItem);

        Log.d(TAG, "fill(), cloudItem: " + cloudItem);

        mImageDownloadingStarter.loadImageFor(cloudItem);
    }

}
