package com.github.aakumykov.yandex_disk_monitor.item_view.view_holders_new.video;

import android.view.View;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.item_view.pager_recyclerview.ItemClickCallback;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders_new.ErrorViewHolder;

public class VideoErrorViewHolder extends ErrorViewHolder {

    public VideoErrorViewHolder(@NonNull View itemView, @NonNull ItemClickCallback itemClickCallback) {
        super(itemView, itemClickCallback);
    }

    @Override
    public void prepareAsPage() {

    }

    @Override
    public void releaseAsPage() {

    }

    @Override
    protected String errorDetails() {
        return getCurrentItem().getVideoFileError();
    }
}
