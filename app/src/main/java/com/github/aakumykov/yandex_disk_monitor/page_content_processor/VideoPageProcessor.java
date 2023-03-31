package com.github.aakumykov.yandex_disk_monitor.page_content_processor;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.dual_page_exo_player.DualPageExoPlayer;
import com.github.aakumykov.yandex_disk_monitor.pager_recyclerview.PagerRecyclerView;

public class VideoPageProcessor extends PageContentProcessor {

    private final DualPageExoPlayer mDualPageExoPlayer;

    public VideoPageProcessor(DualPageExoPlayer dualPageExoPlayer) {
        mDualPageExoPlayer = dualPageExoPlayer;
    }

    @Override
    public void preparePage(@NonNull PagerRecyclerView.Page page) {
        mDualPageExoPlayer.addPage(page);
    }

    @Override
    public void releasePage(@NonNull PagerRecyclerView.Page page) {
        mDualPageExoPlayer.stopSecondaryPlayer();
    }
}
