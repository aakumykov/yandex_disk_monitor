package com.github.aakumykov.yandex_disk_monitor.item_view.view_holders_new;

import android.view.View;
import android.widget.ImageView;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.item_view.pager_recyclerview.ItemClickCallback;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

import java.io.File;

public abstract class PreviewAndBusyViewHolder extends ProgressViewHolder {

    private static final String TAG = PreviewAndBusyViewHolder.class.getSimpleName();
    private final ImageView mPreviewView;

    public PreviewAndBusyViewHolder(@NonNull View itemView, @NonNull ItemClickCallback itemClickCallback) {
        super(itemView, itemClickCallback);
        mPreviewView = itemView.findViewById(R.id.previewView);
    }

    @Override
    public void fillAfterBinding(@NonNull CloudItem cloudItem) {
        super.fillAfterBinding(cloudItem);
        loadImageInto(mPreviewView, new File(cloudItem.getPreviewFilePath()), TAG);
    }

    @Override
    public void prepareAsPage() {

    }

    @Override
    public void releaseAsPage() {

    }

}
