package com.github.aakumykov.yandex_disk_monitor.item_view.view_holders_new;

import android.view.View;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.PreviewDownloadStarter;

public class DownloadLinkNoPreviewViewHolder extends BasicViewHolder {

    private final PreviewDownloadStarter mPreviewDownloadStarter;

    public DownloadLinkNoPreviewViewHolder(@NonNull View itemView,
                                           PreviewDownloadStarter previewDownloadStarter) {
        super(itemView);
        mPreviewDownloadStarter = previewDownloadStarter;
    }

    @Override
    public void fill(@NonNull CloudItem cloudItem) {
        mPreviewDownloadStarter.loadPreviewFor(cloudItem);
    }
}
