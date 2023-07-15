package com.github.aakumykov.yandex_disk_monitor.utils;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.google.android.exoplayer2.MediaItem;
import com.google.android.exoplayer2.MediaMetadata;


public class MediaItemHelper {

    public static MediaItem cloudItemToMediaItem(@NonNull CloudItem cloudItem) {

        if (!cloudItem.isVideo())
            throw new IllegalArgumentException("CloudItem is not video item: "+cloudItem);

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
