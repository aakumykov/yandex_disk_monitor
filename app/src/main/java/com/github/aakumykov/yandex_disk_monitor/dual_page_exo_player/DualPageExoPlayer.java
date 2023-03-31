package com.github.aakumykov.yandex_disk_monitor.dual_page_exo_player;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.google.android.exoplayer2.ExoPlayer;
import com.google.android.exoplayer2.MediaItem;
import com.google.android.exoplayer2.MediaMetadata;

public class DualPageExoPlayer extends AbstractDualPageExoPlayer {

    public DualPageExoPlayer(ExoPlayer exoPlayer) {
        super(exoPlayer);
    }

    @Override
    protected MediaItem videoItem2mediaItem(CloudItem cloudItem) {

        MediaMetadata mediaMetadata = new MediaMetadata.Builder()
                .setTitle(cloudItem.name)
                .build();

        final String downloadLink = cloudItem.getDownloadLink();

        return new MediaItem.Builder()
                .setUri(downloadLink)
                .setMediaMetadata(mediaMetadata)
                .build();
    }
}
