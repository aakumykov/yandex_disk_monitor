package com.github.aakumykov.yandex_disk_monitor.item_view.view_holders_new.video;

import android.view.View;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.item_view.pager_recyclerview.ItemClickCallback;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders_new.PreviewAndBusyViewHolder;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.VideoDownloadingStarter;

public class VideoBusyViewHolder extends PreviewAndBusyViewHolder {

    private static final String TAG = VideoBusyViewHolder.class.getSimpleName();
    private final VideoDownloadingStarter mVideoDownloadingStarter;

    public VideoBusyViewHolder(@NonNull View itemView, @NonNull ItemClickCallback itemClickCallback,
                               VideoDownloadingStarter videoDownloadingStarter) {
        super(itemView, itemClickCallback);
        mVideoDownloadingStarter = videoDownloadingStarter;
    }

    @Override
    public void fill(@NonNull CloudItem cloudItem) {
        super.fill(cloudItem);
//        mVideoDownloadingStarter.loadVideoFile(cloudItem.id);
    }

    @Override
    protected String progressMessage() {
        return getString(R.string.progress_message_downloading_video);
    }
}
