package com.github.aakumykov.yandex_disk_monitor.item_viewing.view_holders.video;

import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;

import androidx.annotation.NonNull;
import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.item_video_player.ItemPlayerState;
import com.github.aakumykov.yandex_disk_monitor.item_video_player.ItemVideoPlayer;
import com.github.aakumykov.yandex_disk_monitor.item_video_player.PlayerViewHolder;
import com.github.aakumykov.yandex_disk_monitor.item_viewing.pager_recyclerview.ItemClickCallback;
import com.github.aakumykov.yandex_disk_monitor.item_viewing.view_holders.PreviewViewHolder;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.utils.EnumUtils;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;
import com.google.android.exoplayer2.ui.StyledPlayerView;

public class VideoSuccessViewHolder extends PreviewViewHolder implements PlayerViewHolder {

    private static final String TAG = VideoSuccessViewHolder.class.getSimpleName();

    private final ImageView mPreviewView;
    private final View mPlayIcon;
    private final StyledPlayerView mPlayerView;
    private final ProgressBar mWaitingThrobber;

    private final ItemVideoPlayer mItemVideoPlayer;
    private final Observer<? super ItemPlayerState> mPlayerStateObserver;
    private final LifecycleOwner mParentViewLifecycleOwner;


    public VideoSuccessViewHolder(@NonNull View itemView,
                                  LifecycleOwner parentViewLifecycleOwner,
                                  @NonNull ItemClickCallback itemClickCallback,
                                  ItemVideoPlayer itemVideoPlayer
    ) {
        super(itemView, itemClickCallback);

        mItemVideoPlayer = itemVideoPlayer;
        mParentViewLifecycleOwner = parentViewLifecycleOwner;

        mPlayerView = itemView.findViewById(R.id.playerView);
        mPreviewView = itemView.findViewById(R.id.previewView);
        mPlayIcon = itemView.findViewById(R.id.videoPlayIcon);
        mWaitingThrobber = itemView.findViewById(R.id.videoWaitingThrobber);

        mPlayerStateObserver = (Observer<ItemPlayerState>) this::onPlayerStateChanged;

        itemView.findViewById(R.id.videoPlayIcon).setOnClickListener(v -> startPlayer());
    }


    @Override
    public ImageView getPreviewView() {
        return mPreviewView;
    }

    @Override
    public void fillAfterBinding(@NonNull CloudItem cloudItem) {
        super.fillAfterBinding(cloudItem);
        subscribeToPlayerState();
    }


    @Override
    public void prepareOnPageChange() {

    }

    @Override
    public void releaseOnPageChange() {
        stopPlaying();
    }


    private void onPlayerStateChanged(@NonNull final ItemPlayerState itemPlayerState) {

        if (playedItemIsOther()) {
            displayPreview();
            showPlayIcon();
            return;
        }

        switch (itemPlayerState) {
            case IDLE:
//                hideError();
                hideWaiting();

                showPreviewInsteadOfPlayer();
                showPlayIcon();
                break;

            case STOPPED:
                hideWaiting();

                showPreviewInsteadOfPlayer();
                showPlayIcon();
                break;

            case BUSY:
                hideError();
                hidePlayIcon();

                showWaiting();
                showPreviewInsteadOfPlayer();
                break;

            case PLAYING:
                hideWaiting();
                hidePlayIcon();
                hideError();

                showPlayerInsteadOfPreview();
                break;

            case ERROR:
                hideWaiting();

                showAndLogError(mItemVideoPlayer.getError());
                showPreviewInsteadOfPlayer();
                showPlayIcon();
                break;

            default:
                EnumUtils.throwUnknownValue(itemPlayerState);
        }
    }

    private boolean playedItemIsOther() {
        final CloudItem playedItem = mItemVideoPlayer.getCurrentItem();
        return null != playedItem && !playedItem.id.equals(getCurrentItem().id);
    }



    private void startPlayer() {
        mItemVideoPlayer.play(getCurrentItem());
    }
    private void stopPlaying() {
        mItemVideoPlayer.stop();
    }



    private void showPlayerInsteadOfPreview() {
        hidePreview();
        bindPlayerViewToPlayer();
        showPlayerView();
    }

    private void showPreviewInsteadOfPlayer() {
        hidePlayerView();
        unbindPlayerViewFromPlayer();
        displayPreview();
    }


    private void showWaiting() {
        showView(mWaitingThrobber);
    }
    private void hideWaiting() {
        hideView(mWaitingThrobber);
    }


    private void showPlayIcon() {
        showView(mPlayIcon);
    }
    private void hidePlayIcon() {
        hideView(mPlayIcon);
    }


    private void showPreview() {
        showView(mPreviewView);
    }
    private void hidePreview() {
        hideView(mPreviewView);
    }


    private void showPlayerView() {
        showView(mPlayerView);
    }
    private void hidePlayerView() {
        hideView(mPlayerView);
    }


    public void showAndLogError(final Exception e) {
        showAndLogErrorReal(ExceptionUtils.getErrorMessage(e), false);
        Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
    }
    private void showAndLogError(String errorMsg) {
        showAndLogErrorReal(errorMsg, true);
    }
    private void showAndLogErrorReal(String errorMsg, boolean logError) {
        showErrorMessage(errorMsg);
        if (logError)
            Log.e(TAG, errorMsg);
    }
    private void hideError() {
        hideErrorMessage();
    }


    private void bindPlayerViewToPlayer() {
        mItemVideoPlayer.setPlayerView(this);
    }
    private void unbindPlayerViewFromPlayer() {
        mItemVideoPlayer.unsetPlayerView();
    }


    private void subscribeToPlayerState() {
        LiveData<ItemPlayerState> playerStateLiveData = mItemVideoPlayer.getPlayerStateLiveData();
        playerStateLiveData.observe(mParentViewLifecycleOwner, mPlayerStateObserver);
    }

    @Override
    public StyledPlayerView getPlayerView() {
        return mPlayerView;
    }
}
