package com.github.aakumykov.yandex_disk_monitor.item_viewing.view_holders.video;

import android.view.View;
import android.widget.ImageView;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.item_viewing.pager_recyclerview.ItemClickCallback;
import com.github.aakumykov.yandex_disk_monitor.item_viewing.view_holders.PreviewViewHolder;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.VideoDownloadingStarter;

public class VideoIdleViewHolder extends PreviewViewHolder {

    private final ImageView mPreviewView;
    private final VideoDownloadingStarter mVideoDownloadingStarter;

    public VideoIdleViewHolder(@NonNull View itemView, @NonNull ItemClickCallback itemClickCallback,
                               VideoDownloadingStarter videoDownloadingStarter) {
        super(itemView, itemClickCallback);
        mPreviewView = itemView.findViewById(R.id.previewView);
        mVideoDownloadingStarter = videoDownloadingStarter;

        itemView.findViewById(R.id.downloadingProgressView).setOnClickListener(v -> {
            mVideoDownloadingStarter.loadVideoFile(getCurrentItem().id);
        });
    }

    @Override
    public ImageView getPreviewView() {
        return mPreviewView;
    }

    @Override
    public void prepareOnPageChange() {

    }

    @Override
    public void releaseOnPageChange() {

    }
}
