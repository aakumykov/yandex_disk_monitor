package com.github.aakumykov.yandex_disk_monitor.item_view.view_holders_new.video;

import android.view.View;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.item_view.pager_recyclerview.ItemClickCallback;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders_new.BasicViewHolder;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.utils.MediaItemHelper;
import com.google.android.exoplayer2.ExoPlayer;

public class VideoSuccessViewHolder extends BasicViewHolder {

    private final ExoPlayer mExoPlayer;

    public VideoSuccessViewHolder(@NonNull View itemView, @NonNull ItemClickCallback itemClickCallback) {
        super(itemView, itemClickCallback);

        mExoPlayer = new ExoPlayer.Builder(itemView.getContext()).build();
        mExoPlayer.setPlayWhenReady(false);
    }

    @Override
    public void fill(@NonNull CloudItem cloudItem) {
        super.fill(cloudItem);
        mExoPlayer.setMediaItem(MediaItemHelper.cloudItemToMediaItem(cloudItem));
        mExoPlayer.prepare();
    }
}
