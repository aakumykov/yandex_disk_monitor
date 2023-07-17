package com.github.aakumykov.yandex_disk_monitor.item_view.view_holders_new.video;

import android.view.View;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.dual_page_exo_player.DualPageExoPlayer;
import com.github.aakumykov.yandex_disk_monitor.item_view.pager_recyclerview.ItemClickCallback;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders_new.BasicViewHolder;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

public class VideoSuccessViewHolder extends BasicViewHolder {

    private final DualPageExoPlayer mDualPageExoPlayer;

    public VideoSuccessViewHolder(@NonNull View itemView, @NonNull ItemClickCallback itemClickCallback,
                                  DualPageExoPlayer dualPageExoPlayer) {
        super(itemView, itemClickCallback);
        mDualPageExoPlayer = dualPageExoPlayer;
    }

    @Override
    public void fill(@NonNull CloudItem cloudItem) {
        super.fill(cloudItem);
    }
}
