package com.github.aakumykov.yandex_disk_monitor.dual_page_exo_player;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.utils.MediaItemHelper;
import com.google.android.exoplayer2.ExoPlayer;
import com.google.android.exoplayer2.MediaItem;

public class DualPageExoPlayer extends AbstractDualPageExoPlayer {

    public DualPageExoPlayer(ExoPlayer exoPlayer) {
        super(exoPlayer);
    }

    @Override
    protected MediaItem videoItem2mediaItem(CloudItem cloudItem) {
        return MediaItemHelper.cloudItemToMediaItem(cloudItem);
    }
}
