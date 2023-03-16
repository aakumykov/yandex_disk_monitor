package com.github.aakumykov.yandex_disk_monitor.item_view.view_holders;

import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ProgressBar;

import androidx.annotation.Nullable;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.item_view.ViewHolderCallback;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.utils.PicassoHelper;
import com.google.android.exoplayer2.MediaItem;
import com.google.android.exoplayer2.Player;
import com.google.android.exoplayer2.SimpleExoPlayer;
import com.google.android.exoplayer2.ui.StyledPlayerView;

public class VideoViewHolder extends ItemViewHolder {

    private static final String TAG = VideoViewHolder.class.getSimpleName();
    private final ImageView mPreview;
    private final ProgressBar mProgressBar;
    private final ImageView mPlayerStartButton;
    private final StyledPlayerView mPlayerView;
    private final ImageButton mPlayButton;
    private final ImageButton mStopButton;

    private SimpleExoPlayer mExoPlayer;

    public VideoViewHolder(View view, ViewHolderCallback callback) {
        super(view, callback);

        mPreview = view.findViewById(R.id.videoPreview);
        mProgressBar = view.findViewById(R.id.progressBar);
        mPlayerStartButton = view.findViewById(R.id.playerStartView);
        mPlayerView = view.findViewById(R.id.playerView);

        mPlayButton = view.findViewById(R.id.playButton);
        mStopButton = view.findViewById(R.id.stopButton);

        mPlayerStartButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startPlayingVideo();
            }
        });

        mPlayButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (null != mExoPlayer)
                    mExoPlayer.play();
            }
        });

        mStopButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (null != mExoPlayer)
                    mExoPlayer.stop();
            }
        });
    }

    private void startPlayingVideo() {
        if (null != mExoPlayer)
            mExoPlayer.play();
    }

    @Override
    public void fill(CloudItem cloudItem) {
        super.fill(cloudItem);

        PicassoHelper.showImage(mPreview, cloudItem.getPreviewFilePath());

        mExoPlayer = new SimpleExoPlayer.Builder(mPlayerView.getContext()).build();
        mExoPlayer.addListener(new PlayerCallback(cloudItem));
        mExoPlayer.setMediaItem(MediaItem.fromUri(cloudItem.getDownloadLink()));
        mExoPlayer.setPlayWhenReady(false);
        mExoPlayer.prepare();
    }

    @Override
    public void release() {
        mPlayerView.setPlayer(null);
        mExoPlayer.stop();
        mExoPlayer.release();
    }


    private class PlayerCallback implements Player.Listener {

        private final CloudItem mCloudItem;

        public PlayerCallback(CloudItem cloudItem) {
            mCloudItem = cloudItem;
        }

        @Override
        public void onIsPlayingChanged(boolean isPlaying) {

        }

        @Override
        public void onPlaybackStateChanged(int playbackState) {
            switch (playbackState) {
                case Player.STATE_IDLE:
                case Player.STATE_ENDED:
                    showPlayerIdle(mCloudItem.getPreviewFilePath());
                    break;
                case Player.STATE_BUFFERING:
                    showPlayerBusy();
                    break;
                case Player.STATE_READY:
                    showPlayerReady();
                    break;
                default:
                    Player.Listener.super.onPlaybackStateChanged(playbackState);
            }
        }
    }


    private void showPlayerIdle(String previewFilePath) {
        show(mPreview);
        hide(mProgressBar);
        show(mPlayerStartButton);
        hide(mPlayerView);
    }

    private void showPlayerBusy() {
        hide(mPreview);
        show(mProgressBar);
        hide(mPlayerStartButton);
        hide(mPlayerView);
    }

    private void showPlayerReady() {
        hide(mPreview);
        hide(mProgressBar);
        hide(mPlayerStartButton);
        show(mPlayerView);
    }





    private void hide(@Nullable View view) {
        if (null != view)
            view.setVisibility(View.GONE);
    }

    private void show(@Nullable View view) {
        if (null != view)
            view.setVisibility(View.VISIBLE);
    }
}
