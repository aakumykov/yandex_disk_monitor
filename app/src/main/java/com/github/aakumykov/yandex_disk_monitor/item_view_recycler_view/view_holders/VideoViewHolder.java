package com.github.aakumykov.yandex_disk_monitor.item_view_recycler_view.view_holders;

import android.net.Uri;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.dual_page_exo_player.DualPageExoPlayer;
import com.github.aakumykov.yandex_disk_monitor.enums.OpState;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.pager_recyclerview.ItemClickCallback;
import com.github.aakumykov.yandex_disk_monitor.pager_recyclerview.PagerRecyclerView;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;
import com.google.android.exoplayer2.ui.StyledPlayerView;
import com.squareup.picasso.Callback;
import com.squareup.picasso.Picasso;

import java.io.File;

public class VideoViewHolder extends ItemViewHolder {

    private static final long PLAYER_CONTROLS_DISMISS_DELAY_MS = 500L;
    private static final String TAG = VideoViewHolder.class.getSimpleName();
    private final StyledPlayerView mPlayerView;
    private final ImageView mMainIcon;
    private final ImageView mPreviewView;
    private final DualPageExoPlayer mDualPageExoPlayer;

    public VideoViewHolder(@NonNull View view,
                           @NonNull ItemClickCallback itemClickCallback,
                           @NonNull DualPageExoPlayer dualPageExoPlayer) {
        super(view, itemClickCallback);

        mPlayerView = view.findViewById(R.id.playerView);
        mPreviewView = view.findViewById(R.id.previewView);
        mMainIcon = view.findViewById(R.id.videoViewHolderMainIcon);

        mDualPageExoPlayer = dualPageExoPlayer;
    }


    @Override
    public void fillWithCloudItem(CloudItem cloudItem) {
        super.fillWithCloudItem(cloudItem);

        displayPreview(cloudItem);

        mMainIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (OpState.isSuccess(cloudItem.getVideoFileState()))
                    mDualPageExoPlayer.playCurrentItem();
                else
                    mItemClickCallback.onItemClicked(mItemView, cloudItem);
            }
        });
    }

    @Override
    public void prepare(@NonNull CloudItem cloudItem) {
        final PagerRecyclerView.Page page = new PagerRecyclerView.Page(this, cloudItem);
        mDualPageExoPlayer.addPage(page);
    }

    @Override
    public void release(@NonNull CloudItem cloudItem) {
        mDualPageExoPlayer.stopSecondaryPlayer();
    }


    @Deprecated
    public StyledPlayerView getPlayerView() {
        return mPlayerView;
    }


    public void showPreview() {
        hideView(mPlayerView);
        showMainIcon(R.drawable.ic_video_play);
        showView(mPreviewView);
    }

    public void showWaiting() {
        hideView(mPlayerView);
        showPreview();
        showMainIcon(R.drawable.ic_video_play_waiting);
    }

    public void showVideoReadyToPlay() {
        hideView(mMainIcon);
        hideView(mPreviewView);
        showView(mPlayerView);

        hidePlayerControls();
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


    private void showMainIcon(@DrawableRes int drawableRes) {
        mMainIcon.setImageResource(drawableRes);
        showView(mMainIcon);
    }

    private void hideMainIcon() {
        hideView(mMainIcon);
    }


    private void hidePlayerControls() {
        mPlayerView.postDelayed(mPlayerView::hideController, PLAYER_CONTROLS_DISMISS_DELAY_MS);
    }

    public View getMainIcon() {
        return mMainIcon;
    }
}
