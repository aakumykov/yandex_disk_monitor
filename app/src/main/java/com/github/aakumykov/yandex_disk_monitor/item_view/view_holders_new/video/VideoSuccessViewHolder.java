package com.github.aakumykov.yandex_disk_monitor.item_view.view_holders_new.video;

import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.item_video_player.ItemPlayerState;
import com.github.aakumykov.yandex_disk_monitor.item_video_player.ItemVideoPlayer;
import com.github.aakumykov.yandex_disk_monitor.item_view.pager_recyclerview.ItemClickCallback;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders_new.BasicViewHolder;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.utils.EnumUtils;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;
import com.google.android.exoplayer2.ui.StyledPlayerView;
import com.squareup.picasso.Callback;
import com.squareup.picasso.Picasso;

import java.io.File;

public class VideoSuccessViewHolder extends BasicViewHolder {

    private static final String TAG = VideoSuccessViewHolder.class.getSimpleName();

    private final ImageView mPreviewView;
    private final View mPlayIcon;
    private final StyledPlayerView mPlayerView;
    private final ProgressBar mWaitingThrobber;
    private final TextView mErrorView;

    private final ItemVideoPlayer mItemVideoPlayer;
    @Nullable private LiveData<ItemPlayerState> mPlayerStateLiveData;
    private Observer<? super ItemPlayerState> mPlayerStateObserver;
    private CloudItem mCurrentItem;


    public VideoSuccessViewHolder(@NonNull View itemView,
                                  @NonNull ItemClickCallback itemClickCallback,
                                  ItemVideoPlayer itemVideoPlayer
    ) {
        super(itemView, itemClickCallback);

        mItemVideoPlayer = itemVideoPlayer;

        mPlayerView = itemView.findViewById(R.id.playerView);
        mPreviewView = itemView.findViewById(R.id.previewView);
        mPlayIcon = itemView.findViewById(R.id.videoPlayIcon);
        mWaitingThrobber = itemView.findViewById(R.id.videoWaitingThrobber);
        mErrorView = itemView.findViewById(R.id.videoErrorView);

        mPlayerStateObserver = (Observer<ItemPlayerState>) this::onPlayerStateChanged;

        itemView.findViewById(R.id.videoPlayIcon).setOnClickListener(v -> {
            mItemVideoPlayer.play(mCurrentItem);
        });
    }


    @Override
    public void fill(@NonNull CloudItem cloudItem) {
        super.fill(cloudItem);

        mCurrentItem = cloudItem;

        /* Если VideoSuccessViewHolder запускается не является изначальным, а появляется
        * в череде сменяющих друг друга ViewHolder-ов семейства, метод prepare() не вызывется,
        * и подписку нужно организовывать "вручную". */
        if (null == mPlayerStateLiveData)
            subscribeToPlayerState();
    }

    public void prepare() {
        subscribeToPlayerState();
    }

    public void release() {
        // Нельзя стирать поле mCurrentItem, так как ViewHolder продолжает жить,
        // и его значение нужно для отображения Preview.
        mItemVideoPlayer.stop();
        unsubscribeFromPlayerState();
        detachPlayerFromView();
    }

    private void onPlayerStateChanged(final ItemPlayerState itemPlayerState) {
        switch (itemPlayerState) {
            case IDLE:
            case STOPPED:
                hideError();
                hideWaiting();
                hideVideo();

                detachPlayerFromView();

                showPreview();
                showPlayIcon();
                break;

            case BUSY:
                hideError();
                hideVideo();
                hidePlayIcon();

                showWaiting();
                showPreview();
                break;

            case PLAYING:
                hideWaiting();
                hidePlayIcon();
                hidePreview();
                hideError();

                attachPlayerToView();

                showVideo();
                break;

            case ERROR:
                hideWaiting();
                hideVideo();

                detachPlayerFromView();

                showError(mItemVideoPlayer.getError());
                showPreview(true);
                showPlayIcon();
                break;

            default:
                EnumUtils.throwUnknownValue(itemPlayerState);
        }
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
        showPreview(false);
    }
    private void showPreview(boolean suppressSelfError) {

        // FIXME: выполняет два действия?
        showView(mPreviewView);

        final String previewFilePath = mCurrentItem.getPreviewFilePath();

        if (null == previewFilePath) {
            if (!suppressSelfError)
                showError(getString(R.string.ERROR_no_preview_file_path));
            return;
        }

        Picasso.get().load(new File(previewFilePath))
                .into(mPreviewView, new Callback() {
                    @Override
                    public void onSuccess() {
                        Log.d(TAG, "onSuccess() called");
                    }

                    @Override
                    public void onError(Exception e) {
                        if (!suppressSelfError)
                            showError(e);
                        Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
                    }
                });
    }
    private void hidePreview() {
        hideView(mPreviewView);
    }


    private void showVideo() {
        showView(mPlayerView);
    }
    private void hideVideo() {
        hideView(mPlayerView);
    }

    public void showError(final Exception e) {
        showError(ExceptionUtils.getErrorMessage(e));
    }
    private void showError(String errorMsg) {
        mErrorView.setText(errorMsg);
        showView(mErrorView);
    }
    private void hideError() {
        mErrorView.setText("");
        hideView(mErrorView);
    }


    private void attachPlayerToView() {
        mItemVideoPlayer.bindPlayerToView(mPlayerView);
    }

    private void detachPlayerFromView() {
        mItemVideoPlayer.unbindPlayerFromView(mPlayerView);
    }


    private void subscribeToPlayerState() {
        mPlayerStateLiveData = mItemVideoPlayer.getPlayerStateLiveData();
        mPlayerStateLiveData.observeForever(mPlayerStateObserver);
    }

    private void unsubscribeFromPlayerState() {
        if (null != mPlayerStateLiveData) {
            mPlayerStateLiveData.removeObserver(mPlayerStateObserver);
            mPlayerStateLiveData = null;
        }
    }
}
