package com.github.aakumykov.yandex_disk_monitor.item_view.view_holders;

import android.net.Uri;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;

import androidx.annotation.DrawableRes;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.item_view.ViewHolderCallback;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;
import com.google.android.exoplayer2.ui.StyledPlayerView;
import com.squareup.picasso.Callback;
import com.squareup.picasso.Picasso;

import java.io.File;

public class VideoViewHolder extends ContentReadyViewHolder {

    private static final long PLAYER_CONTROLS_DISMISS_DELAY_MS = 500L;
    private static final String TAG = VideoViewHolder.class.getSimpleName();
    private final StyledPlayerView mPlayerView;
    private final ImageView mMainIcon;
    private final ImageView mPreviewView;

    public VideoViewHolder(View view, ViewHolderCallback callback) {
        super(view, callback);
        mPlayerView = view.findViewById(R.id.playerView);
        mPreviewView = view.findViewById(R.id.previewView);
        mMainIcon = view.findViewById(R.id.videoViewHolderMainIcon);
    }


    @Override
    public void fill(CloudItem cloudItem) {
        super.fill(cloudItem);
        displayPreview(cloudItem);
    }

    public StyledPlayerView getPlayerView() {
        return mPlayerView;
    }

    @Override
    public boolean hasRootView(View view) {
        return mItemView.equals(view);
    }


    public void showPreview() {
        hide(mPlayerView);
        showMainIcon(R.drawable.ic_play);
        show(mPreviewView);
    }

    public void showWaiting() {
        hide(mPlayerView);
        showPreview();
        showMainIcon(R.drawable.ic_waiting);
    }

    public void showVideoReadyToPlay() {
        hide(mMainIcon);
        hide(mPreviewView);
        show(mPlayerView);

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
        show(mMainIcon);
    }

    private void hideMainIcon() {
        hide(mMainIcon);
    }


    private void hidePlayerControls() {
        mPlayerView.postDelayed(mPlayerView::hideController, PLAYER_CONTROLS_DISMISS_DELAY_MS);
    }

    public View getMainIcon() {
        return mMainIcon;
    }
}
