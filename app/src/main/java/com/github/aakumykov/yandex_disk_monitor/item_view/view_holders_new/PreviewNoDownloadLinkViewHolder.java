package com.github.aakumykov.yandex_disk_monitor.item_view.view_holders_new;

import android.view.View;
import android.widget.ImageView;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.item_view.pager_recyclerview.ItemClickCallback;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.worker_starters.DownloadLinkLoadingStarter;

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
    public void fillAfterBinding(@NonNull CloudItem cloudItem) {
        super.fillAfterBinding(cloudItem);
        mDownloadLinkLoadingStarter.getDownloadLinkFor(cloudItem);

//        loadImageInto(mPreviewView, new File(cloudItem.getPreviewFilePath()), TAG);
        loadImageToView(mPreviewView, cloudItem.getPreviewFilePath(), new BasicViewHolder.ImageLoadingErrorCallback() {
            public void onImageLoadingError(String errorMsg) {
                mPreviewView.setImageResource(R.drawable.ic_image_error);
                hideProgressBar();
            }
        });
    }

    @Override
    public void prepareAsPage() {

    }

    @Override
    public void releaseAsPage() {

    }

    @Override
    protected String progressMessage() {
        return getString(R.string.progress_message_getting_download_link);
    }
}
