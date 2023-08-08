package com.github.aakumykov.yandex_disk_monitor.item_view.view_holders_new.video;

import android.view.View;
import android.widget.ImageView;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.item_view.pager_recyclerview.ItemClickCallback;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders_new.PreviewViewHolder;

public class VideoBusyViewHolder extends PreviewViewHolder {

    private static final String TAG = VideoBusyViewHolder.class.getSimpleName();
    private final ImageView mPreviewView;

    public VideoBusyViewHolder(@NonNull View itemView, @NonNull ItemClickCallback itemClickCallback) {
        super(itemView, itemClickCallback);
        mPreviewView = itemView.findViewById(R.id.previewView);
    }

    @Override
    public ImageView previewView() {
        return mPreviewView;
    }

    @Override
    public void prepareAsPage() {

    }

    @Override
    public void releaseAsPage() {

    }
}
