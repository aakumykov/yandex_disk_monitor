package com.github.aakumykov.yandex_disk_monitor.item_video_player;

import android.util.Log;

import androidx.annotation.Nullable;

import com.github.aakumykov.yandex_disk_monitor.data_sources.VideoLocalDataSource;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;
import com.google.android.exoplayer2.ExoPlayer;

import java.io.FileNotFoundException;

public class MyItemVideoPlayer extends ItemExoPlayer<CloudItem> {

    private static final String TAG = MyItemVideoPlayer.class.getSimpleName();
    private final VideoLocalDataSource mVideoLocalDataSource;

    public MyItemVideoPlayer(ExoPlayer exoPlayer, VideoLocalDataSource videoLocalDataSource) {
        super(exoPlayer);
        mVideoLocalDataSource = videoLocalDataSource;
    }

    @Override @Nullable
    public VideoItem createVideoItem(CloudItem cloudItem) {

        try {
            return new VideoItem(
                    cloudItem.id,
                    cloudItem.name,
                    mVideoLocalDataSource.getFile(cloudItem)
            );
        }
        catch (FileNotFoundException e) {
            setPlayerError(e);
            Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
            return null;
        }
    }


}
