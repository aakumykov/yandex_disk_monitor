package com.github.aakumykov.yandex_disk_monitor.dual_page_exo_player_new;

import android.util.Log;

import androidx.annotation.NonNull;

import com.github.aakumykov.pager_recyclerview.PagerRecyclerView;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders_new.BasicViewHolder;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders_new.video.ExoPlayerViewHolder;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.utils.VideoMediaItemHelper;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;
import com.google.android.exoplayer2.ExoPlayer;
import com.google.android.exoplayer2.MediaItem;
import com.google.android.exoplayer2.Player;

import java.io.FileNotFoundException;

public class DualPageExoPlayerNew implements Player.Listener {

    private static final String TAG = DualPageExoPlayerNew.class.getSimpleName();
    private final ExoPlayer mExoPlayer;
    private final VideoMediaItemHelper mVideoMediaItemHelper;

    public DualPageExoPlayerNew(ExoPlayer exoPlayer,
                                VideoMediaItemHelper videoMediaItemHelper) {
        mExoPlayer = exoPlayer;
        mVideoMediaItemHelper = videoMediaItemHelper;

        mExoPlayer.addListener(this);
        mExoPlayer.setPlayWhenReady(false);
    }

    public void initVideoInViewHolder(@NonNull final CloudItem cloudItem,
                                      @NonNull final ExoPlayerViewHolder exoPlayerViewHolder) {

        // FIXME: как реагировать на ошибку?

        /*try {
            MediaItem mediaItem = mVideoMediaItemHelper.cloudItemToMediaItem(cloudItem);

            mExoPlayer.setMediaItem(mediaItem);
            mExoPlayer.prepare();

            exoPlayerViewHolder.getPlayerView().setPlayer(mExoPlayer);
            exoPlayerViewHolder.showVideoHidePreview();

        } catch (FileNotFoundException e) {
            Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
            exoPlayerViewHolder.showError(ExceptionUtils.getErrorMessage(e));
        }*/
    }

    public void releaseVideoFromViewHolder(PagerRecyclerView.Page<CloudItem, BasicViewHolder> page) {
        if (page.viewHolder instanceof ExoPlayerViewHolder) {
            ((ExoPlayerViewHolder) page.viewHolder).getPlayerView().setPlayer(null);
            ((ExoPlayerViewHolder) page.viewHolder).hideVideoShowPreview(page.listItem);
        }
    }
}
