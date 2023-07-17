package com.github.aakumykov.yandex_disk_monitor.item_view.view_holders_new;

import android.view.View;
import android.widget.ImageView;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.item_view.pager_recyclerview.ItemClickCallback;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.DownloadLinkLoadingStarter;
import com.squareup.picasso.Callback;
import com.squareup.picasso.Picasso;

import java.io.File;

public class PreviewNoDownloadLinkViewHolder extends ProgressViewHolder {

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
    public void fill(@NonNull CloudItem cloudItem) {
        super.fill(cloudItem);

        mDownloadLinkLoadingStarter.getDownloadLinkFor(cloudItem);

        Picasso.get().load(new File(cloudItem.getPreviewFilePath()))
                .placeholder(R.drawable.ic_image_placeholder)
                .into(mPreviewView, new Callback() {
                    @Override
                    public void onSuccess() {
                    }

                    @Override
                    public void onError(Exception e) {
                        showImageLoadingError(TAG, e);
                    }
                });
    }

    @Override
    protected String progressMessage() {
        return getString(R.string.progress_message_getting_download_link);
    }
}
