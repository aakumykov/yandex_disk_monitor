package com.github.aakumykov.yandex_disk_monitor.item_view.view_holders_new.image;

import android.view.View;
import android.widget.ImageView;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.item_view.pager_recyclerview.ItemClickCallback;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders_new.PreviewViewHolder;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public class ImageBusyViewHolder extends PreviewViewHolder {

    private static final String TAG = ImageBusyViewHolder.class.getSimpleName();
    private final ImageView mPreviewView;

    public ImageBusyViewHolder(@NonNull View itemView, @NonNull ItemClickCallback itemClickCallback) {
        super(itemView, itemClickCallback);
        mPreviewView = itemView.findViewById(R.id.previewView);
    }

    @Override
    public ImageView previewView() {
        return mPreviewView;
    }

    @Override
    public void fillAfterBinding(@NonNull CloudItem cloudItem) {
        super.fillAfterBinding(cloudItem);
    }

    @Override
    public void prepareAsPage() {

    }

    @Override
    public void releaseAsPage() {

    }

}
