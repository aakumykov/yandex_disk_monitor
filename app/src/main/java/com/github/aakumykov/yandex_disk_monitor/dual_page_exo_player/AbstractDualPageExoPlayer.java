package com.github.aakumykov.yandex_disk_monitor.dual_page_exo_player;

import android.util.Log;

import androidx.annotation.Nullable;

import com.github.aakumykov.yandex_disk_monitor.aa_new_tree.image_view_fragment.pager_recyclerview.PagerRecyclerView;
import com.github.aakumykov.yandex_disk_monitor.aa_new_tree.image_view_fragment.pager_recyclerview.view_holders.ItemViewHolder;
import com.github.aakumykov.yandex_disk_monitor.aa_new_tree.image_view_fragment.pager_recyclerview.view_holders.VideoViewHolder;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.google.android.exoplayer2.ExoPlayer;
import com.google.android.exoplayer2.MediaItem;
import com.google.android.exoplayer2.Player;

/**
 * Обеспечивает воспроизведение видео с помощью ExoPlayer-а на парах сменяющих
 * одна другую страниц листалки (pager-а). Главные события листалки: добавление
 * на экран новой страницы, открепление предыдушей (текущей). При этом в текущей
 * странице должно продолжаться воспроизведение видео пока (и если) новая страница
 * не заменит её. После того, как заменит, воспроизведение в "старой" странице
 * должно быть остановлено, а ExoPlayer откреплён от PlayerView.
 *
 * При уничтожении родительских Activity, фрагмента необходимо вызывать метод release()
 * для предотвращения утечки памяти через ExoPlayer.
 */
public abstract class AbstractDualPageExoPlayer implements Player.Listener {

    private static final String TAG = AbstractDualPageExoPlayer.class.getSimpleName();
    private final ExoPlayer mExoPlayer;
    @Nullable private ItemViewHolder mPrimaryPageViewHolder;
    @Nullable private ItemViewHolder mSecondaryPageViewHolder;
    private CloudItem mCurrentCloudItem;


    protected AbstractDualPageExoPlayer(ExoPlayer exoPlayer) {
        mExoPlayer = exoPlayer;
        prepareExoPlayer();
    }


    public void addPage(PagerRecyclerView.Page page) {
        setCloudItem(page.cloudItem);
        setViewHolder(page.itemViewHolder);
    }

    public void playCurrentItem() {
        if (isVideoViewHolder(mPrimaryPageViewHolder)) {
            final VideoViewHolder videoViewHolder = (VideoViewHolder) mPrimaryPageViewHolder;
            videoViewHolder.getPlayerView().setPlayer(mExoPlayer);
            mExoPlayer.setMediaItem(videoItem2mediaItem(mCurrentCloudItem));
            mExoPlayer.setPlayWhenReady(true);
            mExoPlayer.prepare();
        }
    }

    private boolean isVideoViewHolder(ItemViewHolder itemViewHolder) {
        return itemViewHolder instanceof VideoViewHolder;
    }

    public void stopSecondaryPlayer() {
        mExoPlayer.stop();

        if (isVideoViewHolder(mSecondaryPageViewHolder)) {
            final VideoViewHolder videoViewHolder = (VideoViewHolder) mSecondaryPageViewHolder;
            videoViewHolder.getPlayerView().setPlayer(null);
            videoViewHolder.showPreview();
        }
    }

    public void release() {
        mExoPlayer.release();
    }


    protected abstract MediaItem videoItem2mediaItem(CloudItem cloudItem);


    private void prepareExoPlayer() {
        mExoPlayer.addListener(this);
    }

    private void setCloudItem(CloudItem cloudItem) {
        mCurrentCloudItem = cloudItem;
    }

    private void setViewHolder(ItemViewHolder videoViewHolder) {
        releaseSecondaryPlayerView();
        mSecondaryPageViewHolder = mPrimaryPageViewHolder;
        mPrimaryPageViewHolder = videoViewHolder;
    }

    private void releaseSecondaryPlayerView() {
        if (isVideoViewHolder(mSecondaryPageViewHolder))
            ((VideoViewHolder) mSecondaryPageViewHolder).getPlayerView().setPlayer(null);
    }



    @Override
    public void onPlaybackStateChanged(int playbackState) {
        switch (playbackState) {
            case Player.STATE_IDLE:
                showVideoPreview();
                break;

            case Player.STATE_BUFFERING:
                showVideoWaiting();
                break;

            case Player.STATE_READY:
                showVideoReadyToPlay();
                break;

            case Player.STATE_ENDED:
                break;

            default:
                Log.e(TAG, "Неизвестное значение playbackState: "+playbackState);
        }
    }

    private void showVideoReadyToPlay() {
        if (isVideoViewHolder(mPrimaryPageViewHolder))
            ((VideoViewHolder) mPrimaryPageViewHolder).showVideoReadyToPlay();
    }

    private void showVideoWaiting() {
        if (isVideoViewHolder(mPrimaryPageViewHolder))
            ((VideoViewHolder) mPrimaryPageViewHolder).showWaiting();
    }

    private void showVideoPreview() {
        if (isVideoViewHolder(mPrimaryPageViewHolder))
            ((VideoViewHolder) mPrimaryPageViewHolder).showPreview();
    }
}

