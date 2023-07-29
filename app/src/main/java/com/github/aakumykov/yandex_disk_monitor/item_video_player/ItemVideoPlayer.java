package com.github.aakumykov.yandex_disk_monitor.item_video_player;

import android.net.Uri;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.github.aakumykov.yandex_disk_monitor.dagger2.annotations.AppScope;
import com.github.aakumykov.yandex_disk_monitor.data_sources.VideoLocalDataSource;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders_new.video.VideoSuccessViewHolder;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;
import com.google.android.exoplayer2.ExoPlayer;
import com.google.android.exoplayer2.MediaItem;
import com.google.android.exoplayer2.MediaMetadata;
import com.google.android.exoplayer2.PlaybackException;
import com.google.android.exoplayer2.Player;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;

import javax.inject.Inject;

@AppScope
public class ItemVideoPlayer implements Player.Listener {

    private static final String TAG = ItemVideoPlayer.class.getSimpleName();
    private final VideoLocalDataSource mVideoLocalDataSource;
    private final ExoPlayer mExoPlayer;
    @Nullable private CloudItem mCurrentItem;
    private final List<PlaybackException> mErrorList = new ArrayList<>();

    private final MutableLiveData<ItemPlayerState> mItemPlayerStateLiveData =
            new MutableLiveData<>(ItemPlayerState.IDLE);

    @Nullable private VideoSuccessViewHolder mCurrentViewHolder;


    @Inject
    public ItemVideoPlayer(VideoLocalDataSource videoLocalDataSource,
                           ExoPlayer exoPlayer) {
        mVideoLocalDataSource = videoLocalDataSource;
        mExoPlayer = exoPlayer;
        mExoPlayer.addListener(this);
    }


    // Главные методы
    public void play(@NonNull CloudItem cloudItem) {

        mCurrentItem = cloudItem;

        try {
            File videoFile = mVideoLocalDataSource.getFile(cloudItem);
            mExoPlayer.setPlayWhenReady(true);
            mExoPlayer.setMediaItem(createMediaItem(cloudItem, videoFile));
            mExoPlayer.prepare();
        }
        catch (FileNotFoundException e) {
            sendErrorState(cloudItem, e);
        }
    }

    public void stop() {
        mExoPlayer.stop();
    }

    public LiveData<ItemPlayerState> getPlayerStateLiveData() {
        return mItemPlayerStateLiveData;
    }

    public String getError() {
        StringBuilder sb = new StringBuilder();
        for (PlaybackException error : mErrorList) {
            sb.append(ExceptionUtils.getErrorMessage(error));
            sb.append("\n"); }
        return sb.toString();
    }


    @Nullable
    public CloudItem getCurrentItem() {
        return mCurrentItem;
    }

    /*public void setPlayerView(@NonNull PlayerViewHolder playerViewHolder) {
        mCurrentPlayerViewHolder = playerViewHolder;
        playerViewHolder.getPlayerView().setPlayer(mExoPlayer);
    }

    public void unsetPlayerView() {
        if (null != mCurrentPlayerViewHolder)
            mCurrentPlayerViewHolder = null;
    }*/


    public void stopAndRelease() {
        stop();
        unsetPlayerView();
        mCurrentItem = null;
//        mExoPlayer.release();
//        mExoPlayer = null;
    }

    public void releasePlayerView() {

    }



    // Методы отправки статуса
    private void sendState(ItemPlayerState itemPlayerState) {
        mItemPlayerStateLiveData.setValue(itemPlayerState);
    }

    private void sendErrorState(CloudItem cloudItem, Exception e) {
        sendState(ItemPlayerState.ERROR);
    }


    // Методы создания MediaItem
    private MediaItem createMediaItem(CloudItem cloudItem, File videoFile) {
        return new MediaItem.Builder()
                .setUri(Uri.fromFile(videoFile))
                .setMediaMetadata(createMediaMetadata(cloudItem))
                .build();
    }

    private MediaMetadata createMediaMetadata(CloudItem cloudItem) {
        return new MediaMetadata.Builder()
                .setTitle(cloudItem.name)
                .build();
    }


    // Методы Player.Listener
    @Override
    public void onPlaybackStateChanged(int playbackState) {
        switch (playbackState) {
            case Player.STATE_IDLE:
                sendState(ItemPlayerState.IDLE);
                break;
            case Player.STATE_BUFFERING:
                sendState(ItemPlayerState.BUSY);
                break;
            case Player.STATE_READY:
                sendState(ItemPlayerState.PLAYING);
                break;
            case Player.STATE_ENDED:
                sendState(ItemPlayerState.STOPPED);
                break;
            default:
                Log.w(TAG, "onPlaybackStateChanged(), unknown player state: "+playbackState);
        }
    }

    @Override
    public void onIsPlayingChanged(boolean isPlaying) {
        Log.d(TAG, "onIsPlayingChanged() called with: isPlaying = [" + isPlaying + "]");
    }

    @Override
    public void onPlayerError(@NonNull PlaybackException error) {
        processErrorAndSendErrorState(error);
    }

    @Override
    public void onPlayerErrorChanged(@Nullable PlaybackException error) {
        processErrorAndSendErrorState(error);
    }

    private void processErrorAndSendErrorState(PlaybackException error) {
        mErrorList.add(error);
        Log.e(TAG, ExceptionUtils.getErrorMessage(error), error);
        sendErrorState(mCurrentItem, error);
    }

    // FIXME: сомнительный метод...
    public ExoPlayer getExoPlayer() {
        return mExoPlayer;
    }

    public void setPlayerView(VideoSuccessViewHolder videoSuccessViewHolder) {
        mCurrentViewHolder = videoSuccessViewHolder;
        mCurrentViewHolder.getPlayerView().setPlayer(mExoPlayer);
    }
    public void unsetPlayerView() {
        if (null != mCurrentViewHolder) {
//            mCurrentViewHolder.release();
            mCurrentViewHolder.getPlayerView().setPlayer(null);
            mCurrentViewHolder = null;
        }
    }
}
