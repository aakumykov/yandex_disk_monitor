package com.github.aakumykov.yandex_disk_monitor.item_view.view_holders_new.image;

import android.util.Log;
import android.view.View;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.item_view.pager_recyclerview.ItemClickCallback;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders_new.PreviewAndBusyViewHolder;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public class ImageBusyViewHolder extends PreviewAndBusyViewHolder {

    private static final String TAG = ImageBusyViewHolder.class.getSimpleName();

    public ImageBusyViewHolder(@NonNull View itemView, @NonNull ItemClickCallback itemClickCallback) {
        super(itemView, itemClickCallback);
    }

    @Override
    public void fillAfterBinding(@NonNull CloudItem cloudItem) {
        super.fillAfterBinding(cloudItem);
        Log.d(TAG, "fill(), cloudItem: " + cloudItem);
    }

    @Override
    public void prepareAsPage() {

    }

    @Override
    public void releaseAsPage() {

    }

    @Override
    protected String progressMessage() {
        return getString(R.string.progress_message_getting_image);
    }
}
