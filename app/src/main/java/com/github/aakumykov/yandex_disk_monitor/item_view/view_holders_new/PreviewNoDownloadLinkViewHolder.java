package com.github.aakumykov.yandex_disk_monitor.item_view.view_holders_new;

import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.item_view.pager_recyclerview.ItemClickCallback;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.DownloadLinkLoadingStarter;
import com.squareup.picasso.Callback;
import com.squareup.picasso.Picasso;

public class PreviewNoDownloadLinkViewHolder extends ProgressViewHolder {

    private static final String TAG = PreviewNoDownloadLinkViewHolder.class.getSimpleName();
    private final ImageView mPreviewView;
    private final DownloadLinkLoadingStarter mDownloadLinkLoadingStarter;

    public PreviewNoDownloadLinkViewHolder(@NonNull View itemView,
                                           @NonNull ItemClickCallback itemClickCallback,
                                           DownloadLinkLoadingStarter downloadLinkLoadingStarter) {
        super(itemView, itemClickCallback);
        mPreviewView = itemView.findViewById(R.id.previewView);
        mDownloadLinkLoadingStarter = downloadLinkLoadingStarter;

        final TextView fileNameView = itemView.findViewById(R.id.fileNameView);
        final TextView progressMessageView = itemView.findViewById(R.id.progressMessage);
        Log.d(TAG, "fileNameView: "+fileNameView);
        Log.d(TAG, "progressMessageView: "+progressMessageView);
    }

    @Override
    public void fill(@NonNull CloudItem cloudItem) {
        super.fill(cloudItem);

//        mDownloadLinkLoadingStarter.getDownloadLinkFor(cloudItem);

        Picasso.get().load(cloudItem.getPreviewFilePath()).into(mPreviewView, new Callback() {
            @Override
            public void onSuccess() {

            }

            @Override
            public void onError(Exception e) {
                // TODO: как сообщать об ошибке?
            }
        });
    }

    @Override
    protected String progressMessage() {
        return getString(R.string.progress_message_getting_download_link);
    }
}
