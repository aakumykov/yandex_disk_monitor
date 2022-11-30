package com.github.aakumykov.yandex_disk_monitor.fragments;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.github.aakumykov.yandex_disk_monitor.App;
import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.basics.BasicFragment;
import com.github.aakumykov.yandex_disk_monitor.databinding.FragmentImageViewBinding;
import com.github.aakumykov.yandex_disk_monitor.interfaces.Navigator;
import com.github.aakumykov.yandex_disk_monitor.interfaces.TextMessage;
import com.github.aakumykov.yandex_disk_monitor.other.PicassoLoadImageCallback;
import com.github.aakumykov.yandex_disk_monitor.view_models.image_view.ImageViewViewModel;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;
import com.google.android.exoplayer2.ExoPlayer;
import com.google.android.exoplayer2.MediaItem;
import com.google.android.exoplayer2.PlaybackException;
import com.google.android.exoplayer2.Player;
import com.google.android.material.snackbar.BaseTransientBottomBar;
import com.google.android.material.snackbar.Snackbar;
import com.squareup.picasso.Picasso;

public class ImageViewFragment extends BasicFragment
        implements PlayerPanelController {

    public static final String ITEM_ID = "ITEM_ID";
    public static final String IMAGE_FILE_PATH = "IMAGE_FILE_PATH";
    public static final String IMAGE_URL = "IMAGE_URL";
    private static final String TAG = ImageViewFragment.class.getSimpleName();

    private FragmentImageViewBinding mBinding;
    private ImageViewViewModel mViewModel;
    private Navigator mNavigator;
    private String mImageURL;
    private String mCurrentItemId;
    private ExoPlayer mPlayer;


    public static ImageViewFragment create() {
        return new ImageViewFragment();
    }


    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        mViewModel = new ViewModelProvider(getViewModelStore(), App.getAppComponentStatic().getViewModelsFactory()).get(ImageViewViewModel.class);

        mViewModel.getSoundURLLiveData().observe(getViewLifecycleOwner(), this::onSoundURL);
        mViewModel.getSoundErrorMessageLiveData().observe(getViewLifecycleOwner(), this::onSoundErrorMessage);


        mBinding = FragmentImageViewBinding.inflate(inflater, container, false);

        mNavigator = (Navigator) requireActivity();

        return mBinding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        Picasso.get().cancelRequest(mBinding.imageView);
        mBinding = null;

        releasePlayer();
    }

    @Override
    public void onStart() {
        super.onStart();

        Bundle arguments = getArguments();
        if (null != arguments) {
            mCurrentItemId = arguments.getString(ITEM_ID, null);
            mImageURL = arguments.getString(IMAGE_URL);

            loadAndShowImage();
            loadSound();
        }
    }


    private void loadAndShowImage() {

        mBinding.progressBar.setVisibility(View.VISIBLE);

        Picasso.get().load(mImageURL)
                .error(R.drawable.ic_image_error)
                .into(mBinding.imageView, new PicassoLoadImageCallback() {
                    @Override
                    public void onSuccess() {
                        super.onSuccess();
                        mBinding.progressBar.setVisibility(View.GONE);
                        mBinding.imageView.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
                        mBinding.imageView.setVisibility(View.VISIBLE);
                    }

                    @Override
                    public void onError(Exception e) {
                        mBinding.progressBar.setVisibility(View.GONE);
                        mBinding.imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
                        mBinding.imageView.setVisibility(View.VISIBLE);

                        final String errorMsg = getString(R.string.error_loading_image, ExceptionUtils.getErrorMessage(e));
                        showImageError(errorMsg, () -> loadAndShowImage());
                        Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
                    }
                });
    }

    private void loadSound() {
        mViewModel.startWork(mCurrentItemId);
    }


    private void onSoundURL(String soundURL) {
        createSoundPlayer();
        playSoundFromURL(soundURL);
    }

    private void createSoundPlayer() {
        mPlayer = new ExoPlayer.Builder(requireContext()).build();
        mPlayer.addListener(new PlayerEventsListener(this));
        mPlayer.setPlayWhenReady(false);
    }

    private void releasePlayer() {
        if (null != mPlayer)
            mPlayer.release();
    }

    private void playSoundFromURL(String soundURL) {
        final MediaItem soundItem = MediaItem.fromUri(soundURL);
        mPlayer.setMediaItem(soundItem);
        mPlayer.prepare();
    }

    private void onSoundErrorMessage(TextMessage textMessage) {
//        showToast(getString(R.string.error_loading_sound, textMessage.getText(requireContext())));
        setPlayerPanelError();
    }

    private void showImageError(String errorMessage, Runnable tryAgainAction) {
        Snackbar.make(mBinding.getRoot(), errorMessage, BaseTransientBottomBar.LENGTH_LONG)
                .setTextColor(getResources().getColor(R.color.image_view_error_snackbar_text))
                .setAction(R.string.one_more_time, v -> tryAgainAction.run())
                .show();
    }


    private static class PlayerEventsListener implements Player.Listener {

        private final PlayerPanelController mPlayerPanelController;

        private PlayerEventsListener(PlayerPanelController playerPanelController) {
            mPlayerPanelController = playerPanelController;
        }

        @Override
        public void onPlaybackStateChanged(int playbackState) {
            switch (playbackState) {
                case Player.STATE_IDLE:
                case Player.STATE_ENDED:
                    mPlayerPanelController.setPlayerPanelIdle();
                    break;
                case Player.STATE_BUFFERING:
                    mPlayerPanelController.setPlayerPanelWaiting();
                    break;
                case Player.STATE_READY:
                    mPlayerPanelController.setPlayerPanelReady();
                    break;
                default:
                    Player.Listener.super.onPlaybackStateChanged(playbackState);
            }
        }

        @Override
        public void onIsPlayingChanged(boolean isPlaying) {
            if (isPlaying)
                mPlayerPanelController.setPlayerPanelPlaying();
            else
                mPlayerPanelController.setPlayerPanelPaused();
        }

        @Override
        public void onPlayerError(@NonNull PlaybackException error) {
            Player.Listener.super.onPlayerError(error);
        }

        @Override
        public void onPlayerErrorChanged(@Nullable PlaybackException error) {
            Player.Listener.super.onPlayerErrorChanged(error);
        }


    }


    // PlayerPanelController
    @Override
    public void setPlayerPanelIdle() {
        mBinding.soundView.setVisibility(View.GONE);
    }

    @Override
    public void setPlayerPanelWaiting() {
        mBinding.soundView.setImageResource(R.drawable.ic_player_waiting);
        mBinding.soundView.setVisibility(View.VISIBLE);
    }

    @Override
    public void setPlayerPanelReady() {
        mBinding.soundView.setImageResource(R.drawable.ic_player_play);
        mBinding.soundView.setVisibility(View.VISIBLE);
    }

    @Override
    public void setPlayerPanelPlaying() {
        mBinding.soundView.setImageResource(R.drawable.ic_player_pause);
        mBinding.soundView.setVisibility(View.VISIBLE);
    }

    @Override
    public void setPlayerPanelPaused() {
        mBinding.soundView.setImageResource(R.drawable.ic_player_play);
        mBinding.soundView.setVisibility(View.VISIBLE);
    }

    @Override
    public void setPlayerPanelStopped() {
        mBinding.soundView.setImageResource(R.drawable.ic_player_play);
        mBinding.soundView.setVisibility(View.VISIBLE);
    }

    @Override
    public void setPlayerPanelError() {
        mBinding.soundView.setImageResource(R.drawable.ic_player_error);
        mBinding.soundView.setVisibility(View.VISIBLE);
    }
}
