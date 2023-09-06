package com.github.aakumykov.yandex_disk_monitor.utils;

import android.net.Uri;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.data_sources.VideoLocalDataSource;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.google.android.exoplayer2.MediaItem;
import com.google.android.exoplayer2.MediaMetadata;

import java.io.FileNotFoundException;


public class VideoMediaItemHelper {

    private final VideoLocalDataSource mVideoLocalDataSource;

    public VideoMediaItemHelper(VideoLocalDataSource videoLocalDataSource) {
        mVideoLocalDataSource = videoLocalDataSource;
    }

    public MediaItem cloudItemToMediaItem(@NonNull CloudItem cloudItem) throws FileNotFoundException {

        if (!cloudItem.isVideo())
            throw new IllegalArgumentException("CloudItem is not video item: "+cloudItem);

        MediaMetadata mediaMetadata = new MediaMetadata.Builder()
                .setTitle(cloudItem.name)
                .build();

        return new MediaItem.Builder()
                .setUri(Uri.fromFile(mVideoLocalDataSource.getFileFor(cloudItem)))
                .setMediaMetadata(mediaMetadata)
                .build();
    }
}
