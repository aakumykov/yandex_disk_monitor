package com.github.aakumykov.yandex_disk_monitor.dual_page_exo_player;

import android.net.Uri;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.google.android.exoplayer2.ExoPlayer;
import com.google.android.exoplayer2.MediaItem;
import com.google.android.exoplayer2.MediaMetadata;

import java.io.File;

public class DualPageExoPlayer extends AbstractDualPageExoPlayer {

    public DualPageExoPlayer(ExoPlayer exoPlayer) {
        super(exoPlayer);
    }

    @Override
    protected MediaItem videoItem2mediaItem(CloudItem cloudItem) {

        MediaMetadata mediaMetadata = new MediaMetadata.Builder()
                .setTitle(cloudItem.name)
                .build();

        final File file = new File(cloudItem.fileName);

        return new MediaItem.Builder()
                .setUri(Uri.fromFile(file))
                .setMediaMetadata(mediaMetadata)
                .build();
    }
}
