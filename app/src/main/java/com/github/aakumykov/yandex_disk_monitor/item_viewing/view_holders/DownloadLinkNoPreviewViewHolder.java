package com.github.aakumykov.yandex_disk_monitor.item_viewing.view_holders;

import android.view.View;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.item_viewing.pager_recyclerview.ItemClickCallback;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.PreviewDownloadStarter;

public class DownloadLinkNoPreviewViewHolder extends BasicViewHolder {

    private final PreviewDownloadStarter mPreviewDownloadStarter;

    public DownloadLinkNoPreviewViewHolder(@NonNull View itemView,
                                           @NonNull ItemClickCallback itemClickCallback,
                                           PreviewDownloadStarter previewDownloadStarter) {
        super(itemView, itemClickCallback);
        mPreviewDownloadStarter = previewDownloadStarter;
    }

    @Override
    public void fillAfterBinding(@NonNull CloudItem cloudItem) {
        super.fillAfterBinding(cloudItem);
        mPreviewDownloadStarter.loadPreviewFor(cloudItem);
    }

    @Override
    public void prepareOnPageChange() {

    }

    @Override
    public void releaseOnPageChange() {

    }

}
