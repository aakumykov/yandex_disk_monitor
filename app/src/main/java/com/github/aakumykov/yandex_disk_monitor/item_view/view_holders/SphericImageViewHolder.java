package com.github.aakumykov.yandex_disk_monitor.item_view.view_holders;

import android.view.View;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.item_view.ViewHolderCallback;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.pano_viewer.PanoViewer;

public class SphericImageViewHolder extends ItemViewHolder {

    private static final String TAG = SphericImageViewHolder.class.getSimpleName();
    private final PanoViewer mPanoViewer;

    public SphericImageViewHolder(@NonNull View itemView, @NonNull PanoViewer panoViewer,
                                  ViewHolderCallback callback) {
        super(itemView, callback);
        mPanoViewer = panoViewer;
    }

    @Override
    public void prepare(@NonNull CloudItem cloudItem) {
        mPanoViewer.displayImage(cloudItem.getImageFilePath());
    }

    @Override
    public void release(@NonNull CloudItem cloudItem) {
        mPanoViewer.release();
    }
}
