package com.github.aakumykov.yandex_disk_monitor.view_controllers;

import android.content.Context;
import android.view.View;

import androidx.annotation.DrawableRes;

import com.github.aakumykov.player_service.PlayerState;
import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.databinding.FragmentImageViewBinding;
import com.github.aakumykov.yandex_disk_monitor.enums.SoundFileState;
import com.github.aakumykov.yandex_disk_monitor.utils.EnumUtils;
import com.github.aakumykov.yandex_disk_monitor.view_models.image_view.ImageViewViewModel;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;

public class PlayerButtonsController extends DisplayController {

    private final FragmentImageViewBinding mBinding;
    private final ImageViewViewModel mImageViewViewModel;


    public PlayerButtonsController(Context context, FragmentImageViewBinding binding, ImageViewViewModel viewModel) {
        super(context);
        mBinding = binding;
        mImageViewViewModel = viewModel;
    }


    public void onSoundFileStateChanged(SoundFileState soundFileState) {

        @DrawableRes int soundIcon = -1;
        boolean soundViewVisible = true;

        switch (soundFileState) {
            case UNKNOWN:
                soundIcon = R.drawable.ic_image_view_player_unknown;
                break;

            case CHECKING_NOW:
                soundIcon = R.drawable.ic_player_waiting;
                break;

            case CHECKING_ERROR:
            case UPLOADING_ERROR:
            case DOWNLOADING_ERROR:
                soundIcon = R.drawable.ic_player_error;
                break;

            case DOWNLOADING_NOW:
                soundIcon = R.drawable.ic_image_view_sound_state_downloading;
                break;

            case UPLOADING_NOW:
                soundIcon = R.drawable.ic_image_view_sound_state_uploading;
                break;

            case EXISTS_REMOTELY:
                soundIcon = R.drawable.ic_image_view_sound_state_exists_remotely;
                break;

            case NOT_EXISTS_REMOTELY:
            case NOT_EXISTS_LOCALLY:
                soundViewVisible = false;
                break;

            case EXISTS_LOCALLY:
            case EXISTS_BOTH:
                // Использовать статус плеера.
                // FIXME: если убрать это назначение, падает с ошибкой "неизвестный ресурс"
                soundIcon = R.drawable.ic_player_play;
//                playSound();
                break;

            default:
                EnumUtils.throwUnknownValue(soundFileState);
        }

        if (soundViewVisible) {
            mBinding.primaryPlayerButton.setImageResource(soundIcon);
            mBinding.primaryPlayerButton.setVisibility(View.VISIBLE);
        }
        else
            mBinding.primaryPlayerButton.setVisibility(View.GONE);
    }

    public void onPlayerStateChanged(PlayerState playerState) {

        final PlayerState.Mode mode = playerState.getMode();

        switch (mode) {

            case IDLE:
                break;

            case WAITING:
//                showPlayerWaiting();
                break;

            case STOPPED:
                showPlayerStopped();
                break;

            case PLAYING:
                showPlayerPlaying(playerState);
                break;

            case PAUSED:
                showPlayerPaused((PlayerState.Paused) playerState);
                break;

            case RESUMED:
                showPlayerPlaying(playerState);
                break;

            case ERROR:
                showPlayerError((PlayerState.Error) playerState);
                break;

            default:
                EnumUtils.throwUnknownValue(mode);
        }
    }


    private void showPlayerWaiting() {
        mBinding.primaryPlayerButton.setImageResource(R.drawable.ic_player_waiting);
    }

    private void showPlayerStopped() {
        mBinding.primaryPlayerButton.setImageResource(R.drawable.ic_player_play);
        hideSecondaryPlayerButton();
    }

    private void showPlayerPlaying(PlayerState playerState) {
        mBinding.primaryPlayerButton.setImageResource(R.drawable.ic_player_pause);
        showSecondaryPlayerButton();
    }

    private void showPlayerPaused(PlayerState.Paused pausedPlayerState) {
        mBinding.primaryPlayerButton.setImageResource(R.drawable.ic_player_resume);
        showSecondaryPlayerButton();
    }

    private void showPlayerError(PlayerState.Error errorPlayerState) {
        mBinding.primaryPlayerButton.setImageResource(R.drawable.ic_player_error);
        showToast(ExceptionUtils.getErrorMessage(errorPlayerState.getError()));
    }


    private void showSecondaryPlayerButton() {
//        mBinding.secondaryPlayerButton.setVisibility(View.VISIBLE);
        mBinding.secondaryPlayerButton.animate()
                .scaleX(1f).scaleY(1f)
                .setDuration(200)
                .start();
    }

    private void hideSecondaryPlayerButton() {
//        mBinding.secondaryPlayerButton.setVisibility(View.GONE);
        mBinding.secondaryPlayerButton.animate()
                .scaleX(0f).scaleY(0f)
                .setDuration(400)
                .start();
    }

}
