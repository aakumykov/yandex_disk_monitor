package com.github.aakumykov.yandex_disk_monitor.item_view.view_holders;

import android.view.View;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.item_view.ViewHolderCallback;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.google.android.exoplayer2.SimpleExoPlayer;
import com.google.android.exoplayer2.ui.StyledPlayerView;

public class VideoViewHolder extends ItemViewHolder {

    private final StyledPlayerView mPlayerView;
    private final SimpleExoPlayer mExoPlayer;

    public VideoViewHolder(View view, ViewHolderCallback callback) {
        super(view, callback);
        mPlayerView = view.findViewById(R.id.playerView);

        mExoPlayer = new SimpleExoPlayer.Builder(view.getContext()).build();
        mExoPlayer.setPlayWhenReady(false);
    }

    @Override
    public void fill(CloudItem cloudItem) {
        super.fill(cloudItem);
        mPlayerView.setPlayer(mExoPlayer);
    }

    @Override
    public void release() {
        mPlayerView.setPlayer(null);
        mExoPlayer.stop();
        mExoPlayer.release();
    }
}
