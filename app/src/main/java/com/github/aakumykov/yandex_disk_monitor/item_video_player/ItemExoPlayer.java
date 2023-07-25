package com.github.aakumykov.yandex_disk_monitor.item_video_player;

import android.net.Uri;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;
import com.google.android.exoplayer2.ExoPlayer;
import com.google.android.exoplayer2.MediaItem;
import com.google.android.exoplayer2.MediaMetadata;
import com.google.android.exoplayer2.PlaybackException;
import com.google.android.exoplayer2.Player;

import java.util.ArrayList;
import java.util.List;

public abstract class ItemExoPlayer<ItemType>
        implements ItemVideoPlayer<ExoPlayer>,
        Player.Listener
{
    private static final String TAG = ItemExoPlayer.class.getSimpleName();
    private final ExoPlayer mExoPlayer;
    private boolean mIsPlayingNow;
    private boolean mIsPaused;
    @Nullable private VideoItem mCurrentItem;
    @Nullable private Exception mCurrentError;
    private final List<Exception> mErrorList = new ArrayList<>();
    private final MutableLiveData<ItemVideoPlayer.State> mPlayerStateMutableLiveData = new MutableLiveData<>();


    public ItemExoPlayer(ExoPlayer exoPlayer) {
        mExoPlayer = exoPlayer;
        mExoPlayer.addListener(this);
    }

    @Nullable
    public abstract VideoItem createVideoItem(ItemType inputItem);

    protected void setPlayerError(Exception e) {
        setErrorState(e);
    }

    @Override
    public void play(final @NonNull VideoItem videoItem) {
        mCurrentItem = videoItem;
        mExoPlayer.setMediaItem(videoItem2mediaItem(videoItem));
        mExoPlayer.prepare();
    }

    private MediaItem videoItem2mediaItem(final @NonNull VideoItem videoItem) {
        return new MediaItem.Builder()
                .setUri(Uri.fromFile(videoItem.file))
                .setMediaMetadata(videoItem2mediaMetadata(videoItem))
                .build();
    }

    private MediaMetadata videoItem2mediaMetadata(final @NonNull VideoItem videoItem) {
        return new MediaMetadata.Builder()
                .setTitle(videoItem.title)
                .build();
    }

    @Override
    public void pause() {
        mIsPaused = true;
    }

    @Override
    public void resume() {
        mExoPlayer.play();
    }

    @Override
    public void stop() {
        mExoPlayer.stop();
    }

    @Override @Nullable
    public Exception getError() {
        return mCurrentError;
    }

    @Override
    public boolean isPlayingNow() {
        return mIsPlayingNow;
    }

    @Override
    public boolean isPlayingItem(final @NonNull VideoItem videoItem) {
        return null != mCurrentItem && mCurrentItem.equals(videoItem);
    }

    @Override
    public ExoPlayer getPlayer() {
        return mExoPlayer;
    }

    @Override
    public LiveData<State> getStateLiveData() {
        return mPlayerStateMutableLiveData;
    }


    // [Exo]Player.Listener
    @Override
    public void onIsPlayingChanged(boolean isPlaying) {
        if (mIsPaused)
            setPlayerState(State.PAUSED);
        else
            setPlayerState(State.PLAYING);
    }

    @Override
    public void onPlaybackStateChanged(int playbackState) {

        switch (playbackState) {

            case Player.STATE_IDLE:
                setPlayerState(State.IDLE);
                break;

            case Player.STATE_BUFFERING:
                setPlayerState(State.BUSY);
                break;

            case Player.STATE_ENDED:
                mIsPlayingNow = false;
                setPlayerState(State.STOPPED);
                break;

            case Player.STATE_READY:
                break;

            default:
                Log.w(TAG, "onPlaybackStateChanged(), неизвестный статус плеера: "+playbackState);
        }
    }

    @Override
    public void onPlayerError(@NonNull PlaybackException error) {
        setErrorStateAndLog(error);
    }

    @Override
    public void onPlayerErrorChanged(@Nullable PlaybackException error) {
        mErrorList.add(error);
        setErrorStateAndLog(error);
    }


    private void setPlayerState(final State state) {
        mPlayerStateMutableLiveData.setValue(state);
    }

    private void setErrorStateAndLog(PlaybackException error) {
        setErrorState(error);
        Log.e(TAG, ExceptionUtils.getErrorMessage(error), error);
    }

    private void setErrorState(Exception e) {
        mCurrentError = e;
        setPlayerState(State.ERROR);
    }
}
