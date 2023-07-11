package com.github.aakumykov.yandex_disk_monitor.item_view.view_holders;

import android.net.Uri;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.dual_page_exo_player.DualPageExoPlayer;
import com.github.aakumykov.yandex_disk_monitor.enums.OpState;
import com.github.aakumykov.yandex_disk_monitor.item_view.pager_recyclerview.ItemClickCallback;
import com.github.aakumykov.yandex_disk_monitor.item_view.pager_recyclerview.PagerRecyclerView;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.utils.EnumUtils;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;
import com.google.android.exoplayer2.ui.StyledPlayerView;
import com.squareup.picasso.Callback;
import com.squareup.picasso.Picasso;

import java.io.File;

public class VideoViewHolder extends ItemViewHolder {

    private static final long PLAYER_CONTROLS_DISMISS_DELAY_MS = 500L;
    private static final String TAG = VideoViewHolder.class.getSimpleName();
    private final ImageView mPreviewView;
    private final ImageView mVideoActionIcon;
    private final DualPageExoPlayer mDualPageExoPlayer;
    private final StyledPlayerView mPlayerView;
    @Nullable private CloudItem mCurrentItem;

    public VideoViewHolder(@NonNull View view,
                           @NonNull ItemClickCallback itemClickCallback,
                           @NonNull DualPageExoPlayer dualPageExoPlayer) {
        super(view, itemClickCallback);

        mPreviewView = view.findViewById(R.id.previewView);
        mVideoActionIcon = view.findViewById(R.id.videoActionIcon);
        mPlayerView = view.findViewById(R.id.playerView);

        mDualPageExoPlayer = dualPageExoPlayer;
    }


    @Override
    public void fillWithCloudItem(CloudItem cloudItem) {
        super.fillWithCloudItem(cloudItem);

        mCurrentItem = cloudItem;
        mVideoActionIcon.setOnClickListener(this::onVideoIconClicked);

        displayPreview(cloudItem);
        changeVideoActionIcon(cloudItem);

        /*if (cloudItem.hasDownloadLink())
            changeVideoActionIcon(cloudItem);
        else
            showItemIsInPreparingState();*/
    }


    @Override
    public void prepareForViewing(@NonNull CloudItem cloudItem) {
        final PagerRecyclerView.Page page = new PagerRecyclerView.Page(this, cloudItem);
        mDualPageExoPlayer.addPage(page);
    }

    @Override
    public void releaseFromViewing(@NonNull CloudItem cloudItem) {
        mDualPageExoPlayer.stopSecondaryPlayer();
    }

    @Override
    public void release() {

    }


    // Методы, дёргаемые из DialPageExoPlayer-а
    public void switchFromVideoToPreview() {
        hideView(mPlayerView);
        showView(mPreviewView);
    }

    @Deprecated
    public StyledPlayerView getPlayerView() {
        return mPlayerView;
    }



    private void onVideoIconClicked(View view) {

        if (null == mCurrentItem) {
            Log.e(TAG, "onVideoIconClicked(): current item is null");
            return;
        }

        if (OpState.isSuccess(mCurrentItem.getVideoFileState()))
            mDualPageExoPlayer.playCurrentItem();
        else
            mItemClickCallback.onItemClicked(mItemView, mCurrentItem);
    }


    private void displayPreview(CloudItem cloudItem) {

        String previewFilePath = cloudItem.getPreviewFilePath();

        if (null == previewFilePath) {
            mPreviewView.setImageResource(R.drawable.ic_video_placeholder);
            return;
        }

        Uri previewUri = Uri.fromFile(new File(previewFilePath));

        Picasso.get().load(previewUri)
                .error(R.drawable.ic_image_error)
                .into(mPreviewView, new Callback() {
                    @Override
                    public void onSuccess() {

                    }

                    @Override
                    public void onError(Exception e) {
                        Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
                    }
                });
    }

    private void showItemIsInPreparingState() {
        mVideoActionIcon.setImageResource(R.drawable.ic_video_waiting);
        showView(mVideoActionIcon);
    }

    private void changeVideoActionIcon(CloudItem cloudItem) {
        mVideoActionIcon.setImageResource(imageForVideoState(cloudItem));
        showView(mVideoActionIcon);
    }


    // Инкапсуляционные методы
    @DrawableRes
    private int imageForVideoState(CloudItem cloudItem) {
        final OpState videoFileState = cloudItem.getVideoFileState();
        switch (videoFileState) {
            case IDLE:
                return R.drawable.ic_video_download;
            case BUSY:
                return R.drawable.ic_video_waiting;
            case SUCCESS:
                return R.drawable.ic_video_play;
            case ERROR:
                return R.drawable.ic_video_error;
            default:
                EnumUtils.throwUnknownValue(videoFileState);
                return -1;
        }
    }


/*
    private void hidePlayerControls() {
        mPlayerView.postDelayed(mPlayerView::hideController, PLAYER_CONTROLS_DISMISS_DELAY_MS);
    }
*/
}
