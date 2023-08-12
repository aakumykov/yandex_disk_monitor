package com.github.aakumykov.yandex_disk_monitor.item_view.view_holders.video;

import android.view.View;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.work.WorkManager;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.item_view.pager_recyclerview.ItemClickCallback;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders.PreviewViewHolder;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.VideoDownloadingStarter;
import com.github.abdularis.buttonprogress.DownloadButtonProgress;

public class VideoBusyViewHolder extends PreviewViewHolder {

    private static final String TAG = VideoBusyViewHolder.class.getSimpleName();
    private final ImageView mPreviewView;
    private final DownloadButtonProgress mDownloadingProgressView;
    private final VideoDownloadingStarter mVideoDownloadingStarter;

    public VideoBusyViewHolder(@NonNull View itemView, @NonNull ItemClickCallback itemClickCallback,
                               VideoDownloadingStarter videoDownloadingStarter,
                               WorkManager workManager) {
        super(itemView, itemClickCallback);
        mPreviewView = itemView.findViewById(R.id.previewView);
        mDownloadingProgressView = itemView.findViewById(R.id.downloadingProgressView);
        mVideoDownloadingStarter = videoDownloadingStarter;

        mDownloadingProgressView.setOnClickListener(v -> stopDownloadingVideo());

        workManager.getWorkInfoByIdLiveData()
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
        stopDownloadingVideo();
    }

    private void stopDownloadingVideo() {
        mVideoDownloadingStarter.cancelLoadingVideo(getCurrentItem().id);
    }
}
