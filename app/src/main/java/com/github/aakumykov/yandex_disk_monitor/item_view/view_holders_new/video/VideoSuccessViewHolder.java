package com.github.aakumykov.yandex_disk_monitor.item_view.view_holders_new.video;

import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.item_video_player.ItemPlayerState;
import com.github.aakumykov.yandex_disk_monitor.item_video_player.ItemVideoPlayer;
import com.github.aakumykov.yandex_disk_monitor.item_video_player.PlayerViewHolder;
import com.github.aakumykov.yandex_disk_monitor.item_view.pager_recyclerview.ItemClickCallback;
import com.github.aakumykov.yandex_disk_monitor.item_view.view_holders_new.BasicViewHolder;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.utils.EnumUtils;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;
import com.google.android.exoplayer2.ui.StyledPlayerView;
import com.squareup.picasso.Callback;
import com.squareup.picasso.Picasso;

import java.io.File;

public class VideoSuccessViewHolder extends BasicViewHolder implements PlayerViewHolder {

    private static final String TAG = VideoSuccessViewHolder.class.getSimpleName();

    private final ImageView mPreviewView;
    private final View mPlayIcon;
    private final StyledPlayerView mPlayerView;
    private final ProgressBar mWaitingThrobber;
    private final TextView mErrorView;

    private final ItemVideoPlayer mItemVideoPlayer;
    private final Observer<? super ItemPlayerState> mPlayerStateObserver;

    @Nullable private LiveData<ItemPlayerState> mPlayerStateLiveData;

    LifecycleOwner mParentViewLifecycleOwner;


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
        mErrorView = itemView.findViewById(R.id.videoErrorView);

        mPlayerStateObserver = (Observer<ItemPlayerState>) this::onPlayerStateChanged;

        itemView.findViewById(R.id.videoPlayIcon).setOnClickListener(v -> startPlayer());
    }


    @Override
    public void fillAfterBinding(@NonNull CloudItem cloudItem) {
        super.fillAfterBinding(cloudItem);

        subscribeToPlayerState();

        /* Если VideoSuccessViewHolder запускается не является изначальным, а появляется
        * в череде сменяющих друг друга ViewHolder-ов семейства, метод prepare() не вызывется,
        * и подписку нужно организовывать "вручную". */
        /*if (null == mPlayerStateLiveData)
            subscribeToPlayerState();*/
    }


    @Override
    public void prepare() {
//        subscribeToPlayerState();
//        loadPreview();
    }


    @Override
    public void release() {
        /*Нельзя стирать здесь поле mCurrentItem, так как ViewHolder не уничтожается,
        а переходит в резерв, и его значение нужно для отображения Preview в
        "боковых" неактивных страницах.*/
//        stopPlaying();
//        detachVideoPlayer();
//        detachPlayerView();
    }


    private void startPlayer() {
        mItemVideoPlayer.play(getCurrentItem());
    }
    private void stopPlaying() {
        mItemVideoPlayer.stop();
    }


    private void onPlayerStateChanged(@NonNull final ItemPlayerState itemPlayerState) {

        if (playedItemIsOther())
            return;

        switch (itemPlayerState) {
            case IDLE:
            case STOPPED:
                hideError();
                hideWaiting();
                hideVideo();

//                detachVideoPlayer();
                detachPlayerView();

                loadAndShowPreview();
                showPlayIcon();
                break;

            case BUSY:
                hideError();
                hideVideo();
                hidePlayIcon();

                showWaiting();
                loadAndShowPreview();
                break;

            case PLAYING:
                hideWaiting();
                hidePlayIcon();
                hidePreview();
                hideError();

//                attachVideoPlayer();
                attachPlayerView();

                showVideo();
                break;

            case ERROR:
                hideWaiting();
                hideVideo();

//                detachVideoPlayer();
                detachPlayerView();

                showAndLogError(mItemVideoPlayer.getError());
                loadAndShowPreview();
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


    private void loadAndShowPreview() {

        final String previewFilePath = getCurrentItem().getPreviewFilePath();

        if (null == previewFilePath) {
            showAndLogError(getString(R.string.ERROR_no_preview_file_path));
            return;
        }

        Picasso.get().load(new File(previewFilePath))
                .into(mPreviewView, new Callback() {
                    @Override
                    public void onSuccess() {
                        showPreview();
                        showPlayIcon();
                    }

                    @Override
                    public void onError(Exception e) {
                        showAndLogError(e);
                    }
                });
    }

    private void showPreview() {
        showView(mPreviewView);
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


    public void showAndLogError(final Exception e) {
        showAndLogErrorReal(ExceptionUtils.getErrorMessage(e), false);
        Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
    }
    private void showAndLogError(String errorMsg) {
        showAndLogErrorReal(errorMsg, true);
    }
    private void showAndLogErrorReal(String errorMsg, boolean logError) {
        mErrorView.setText(errorMsg);
        showView(mErrorView);
        if (logError)
            Log.e(TAG, errorMsg);
    }
    private void hideError() {
        mErrorView.setText("");
        hideView(mErrorView);
    }


    private void attachVideoPlayer() {
        mPlayerView.setPlayer(mItemVideoPlayer.getExoPlayer());
    }
    private void detachVideoPlayer() {
        mPlayerView.setPlayer(null);
    }


    private void attachPlayerView() {
        mItemVideoPlayer.setPlayerView(this);
    }
    private void detachPlayerView() {
        mItemVideoPlayer.unsetPlayerView();
    }


    private void subscribeToPlayerState() {
        mPlayerStateLiveData = mItemVideoPlayer.getPlayerStateLiveData();
        mPlayerStateLiveData.observe(mParentViewLifecycleOwner, mPlayerStateObserver);
    }

    @Override
    public StyledPlayerView getPlayerView() {
        return mPlayerView;
    }
}
