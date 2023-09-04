package com.github.aakumykov.yandex_disk_monitor.comment_player_gui;

import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.ImageView;

import androidx.annotation.DrawableRes;
import androidx.annotation.Nullable;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.config.AnimationConfig;
import com.github.aakumykov.yandex_disk_monitor.enums.SoundFileState;
import com.github.aakumykov.yandex_disk_monitor.utils.EnumUtils;

import org.checkerframework.checker.nullness.qual.NonNull;

public class CommentPlayerGUI {

    private static final String TAG = CommentPlayerGUI.class.getSimpleName();
    private final ImageView mPrimaryPlayerButton;
    private final ImageView mSecondaryPlayerButton;

    public CommentPlayerGUI(@NonNull ImageView primaryPlayerButton, @NonNull ImageView secondaryPlayerButton) {
        mPrimaryPlayerButton = primaryPlayerButton;
        mSecondaryPlayerButton = secondaryPlayerButton;
    }


    public void onSoundStateChanged(@Nullable SoundFileState soundFileState) {

        if (null == soundFileState) {
            hidePrimaryPlayerButton();
            hideSecondaryPlayerButton();
            return;
        }

        boolean primaryButtonVisible = true;
        boolean secondaryButtonVisible = false;
        @DrawableRes int primaryIcon = R.drawable.ic_player_not_available;

        switch (soundFileState) {
            case UNKNOWN:
                primaryIcon = R.drawable.ic_image_view_player_unknown;
                break;

            case CHECKING_NOW:
                primaryIcon = R.drawable.ic_player_waiting;
                break;

            case CHECKING_ERROR:
            case UPLOADING_ERROR:
            case DOWNLOADING_ERROR:
            case PLAYING_ERROR:
                // TODO: отображать суть ошибки
                primaryIcon = R.drawable.ic_player_error;
                break;

            case RECORDING_NOW:
                primaryIcon = R.drawable.ic_image_view_sound_state_recording_now;
                break;

            case DOWNLOADING_NOW:
                primaryIcon = R.drawable.ic_image_view_sound_state_downloading;
                break;

            case UPLOADING_NOW:
                primaryIcon = R.drawable.ic_image_view_sound_state_uploading;
                break;

            case EXISTS_REMOTELY:
                primaryIcon = R.drawable.ic_image_view_sound_state_exists_remotely;
                break;

            case NOT_EXISTS_REMOTELY:
            case NOT_EXISTS_LOCALLY:
                primaryButtonVisible = false;
                break;

            case EXISTS_LOCALLY:
            case EXISTS_BOTH:
            case STOPPED:
                primaryIcon = R.drawable.ic_player_play;
                break;

            case PLAYING:
                primaryIcon = R.drawable.ic_player_pause;
                secondaryButtonVisible = true;
                break;

            case PAUSED:
                primaryIcon = R.drawable.ic_player_resume;
                secondaryButtonVisible = true;
                break;

            default:
                EnumUtils.throwUnknownValue(soundFileState);
        }

        changePrimaryPlayerButtonIcon(primaryIcon);
        changePlayerButtonsVisibility(primaryButtonVisible, secondaryButtonVisible);
    }


    private void changePrimaryPlayerButtonIcon(@DrawableRes int drawableRes) {
        mPrimaryPlayerButton.setImageResource(drawableRes);
    }

    private void changePlayerButtonsVisibility(boolean primaryButtonVisible, boolean secondaryButtonVisible) {
        if (primaryButtonVisible)
            showPrimaryPlayerButton();
        else
            hidePrimaryPlayerButton();

        if (secondaryButtonVisible)
            showSecondaryPlayerButton();
        else
            hideSecondaryPlayerButton();
    }


    private void showPrimaryPlayerButton() {
        mPrimaryPlayerButton.animate()
                .setInterpolator(new AccelerateDecelerateInterpolator())
//                .scaleX(1f)
//                .scaleY(1f)
                .alpha(1f)
                .setDuration(AnimationConfig.COMMENT_PLAYER_BUTTON_SHOW_DURATION)
                .start();
    }

    private void hidePrimaryPlayerButton() {
        mPrimaryPlayerButton.animate()
//                .scaleX(0f)
//                .scaleY(0f)
                .alpha(0f)
                .setDuration(AnimationConfig.COMMENT_PLAYER_BUTTON_HIDE_DURATION)
                .start();
    }


    private void showSecondaryPlayerButton() {
        mSecondaryPlayerButton.animate()
                .scaleX(1f).scaleY(1f)
                .setDuration(200)
                .start();
    }

    private void hideSecondaryPlayerButton() {
        mSecondaryPlayerButton.animate()
                .scaleX(0f).scaleY(0f)
                .setDuration(400)
                .start();
    }


    public void show() {
        showPrimaryPlayerButton();
        showSecondaryPlayerButton();
    }

    public void hide() {
        hidePrimaryPlayerButton();
        hideSecondaryPlayerButton();
    }
}
