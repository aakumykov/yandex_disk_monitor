package com.github.aakumykov.yandex_disk_monitor.item_view.view_holders_new;

import android.view.View;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.item_view.pager_recyclerview.ItemClickCallback;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.DownloadLinkLoadingStarter;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.PreviewDownloadStarter;

public class NothingViewHolder extends ProgressViewHolder {

    private final DownloadLinkLoadingStarter mDownloadLinkLoadingStarter;
    private final PreviewDownloadStarter mPreviewDownloadStarter;

    public NothingViewHolder(@NonNull View itemView,
                             @NonNull ItemClickCallback itemClickCallback,
                             DownloadLinkLoadingStarter downloadLinkLoadingStarter,
                             PreviewDownloadStarter previewDownloadStarter) {
        super(itemView, itemClickCallback);
        mDownloadLinkLoadingStarter = downloadLinkLoadingStarter;
        mPreviewDownloadStarter = previewDownloadStarter;
    }

    @Override
    public void fillAfterBinding(@NonNull CloudItem cloudItem) {
        super.fillAfterBinding(cloudItem);
        mPreviewDownloadStarter.loadPreviewFor(cloudItem);
        mDownloadLinkLoadingStarter.getDownloadLinkFor(cloudItem);
    }

    @Override
    public void prepareAsPage() {

    }

    @Override
    public void releaseAsPage() {

    }

    @Override
    protected String progressMessage() {
        return getString(R.string.progress_message_preparing);
    }
}
