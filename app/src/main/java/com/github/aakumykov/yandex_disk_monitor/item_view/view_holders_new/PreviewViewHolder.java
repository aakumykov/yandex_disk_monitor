package com.github.aakumykov.yandex_disk_monitor.item_view.view_holders_new;

import android.view.View;
import android.widget.ImageView;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.item_view.pager_recyclerview.ItemClickCallback;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

import java.io.File;

public abstract class PreviewViewHolder extends BasicViewHolder {

    private static final String TAG = PreviewViewHolder.class.getSimpleName();
    private final ImageView mPreviewView;

    public PreviewViewHolder(@NonNull View itemView,
                             @NonNull ItemClickCallback itemClickCallback) {
        super(itemView, itemClickCallback);
        mPreviewView = itemView.findViewById(R.id.previewView);
    }

    @Override
    public void fillAfterBinding(@NonNull CloudItem cloudItem) {
        super.fillAfterBinding(cloudItem);
        displayPreview();
    }

    protected void displayPreview() {

        final CloudItem cloudItem = getCurrentItem();
        final String previewFilePath = cloudItem.getPreviewFilePath();

        if (cloudItem.isPreviewFailed() || null == previewFilePath) {
            mPreviewView.setImageResource(R.drawable.ic_image_error);
            showView(mPreviewView);

        }
        else
            loadImageInto(mPreviewView, new File(previewFilePath), TAG);
    }
}
