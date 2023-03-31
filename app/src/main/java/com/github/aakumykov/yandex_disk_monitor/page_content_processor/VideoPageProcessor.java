package com.github.aakumykov.yandex_disk_monitor.page_content_processor;

import android.view.View;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.dual_page_exo_player.DualPageExoPlayer;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders.VideoViewHolder;
import com.github.aakumykov.yandex_disk_monitor.pager_recyclerview.PagerRecyclerView;

public class VideoPageProcessor extends PageContentProcessor {

    private final DualPageExoPlayer mDualPageExoPlayer;

    public VideoPageProcessor(DualPageExoPlayer dualPageExoPlayer) {
        mDualPageExoPlayer = dualPageExoPlayer;
    }

    @Override
    public void preparePage(@NonNull PagerRecyclerView.Page page) {
        mDualPageExoPlayer.addPage(page);

        final VideoViewHolder videoViewHolder = (VideoViewHolder) page.itemViewHolder;

        videoViewHolder.getMainIcon().setOnClickListener(this::onMainIconClicked);
    }

    private void onMainIconClicked(View view) {
        mDualPageExoPlayer.playCurrentItem();
    }

    @Override
    public void releasePage(@NonNull PagerRecyclerView.Page page) {
        mDualPageExoPlayer.stopSecondaryPlayer();
        mDualPageExoPlayer.release();
    }
}
