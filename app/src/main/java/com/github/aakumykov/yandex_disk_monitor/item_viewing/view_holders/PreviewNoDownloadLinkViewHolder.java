package com.github.aakumykov.yandex_disk_monitor.item_viewing.view_holders;

import android.view.View;
import android.widget.ImageView;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.item_viewing.pager_recyclerview.ItemClickCallback;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.DownloadLinkLoadingStarter;

public class PreviewNoDownloadLinkViewHolder extends PreviewViewHolder {

    private static final String TAG = PreviewNoDownloadLinkViewHolder.class.getSimpleName();
    private final ImageView mPreviewView;
    private final DownloadLinkLoadingStarter mDownloadLinkLoadingStarter;

    public PreviewNoDownloadLinkViewHolder(@NonNull View itemView,
                                           @NonNull ItemClickCallback itemClickCallback,
                                           DownloadLinkLoadingStarter downloadLinkLoadingStarter
                                           ) {
        super(itemView, itemClickCallback);
        mPreviewView = itemView.findViewById(R.id.previewView);
        mDownloadLinkLoadingStarter = downloadLinkLoadingStarter;
    }

    @Override
    public ImageView getPreviewView() {
        return mPreviewView;
    }

    @Override
    public void fillAfterBinding(@NonNull CloudItem cloudItem) {
        super.fillAfterBinding(cloudItem);
        mDownloadLinkLoadingStarter.getDownloadLinkFor(cloudItem);
    }

    @Override
    public void prepareOnPageChange() {

    }

    @Override
    public void releaseOnPageChange() {

    }
}
