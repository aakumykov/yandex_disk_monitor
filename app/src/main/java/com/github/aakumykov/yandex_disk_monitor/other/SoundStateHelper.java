package com.github.aakumykov.yandex_disk_monitor.other;

import android.view.View;
import android.widget.ImageView;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.enums.SoundFileState;
import com.github.aakumykov.yandex_disk_monitor.utils.EnumUtils;

public class SoundStateHelper {

    private static final String TAG = SoundStateHelper.class.getSimpleName();

    public static void displaySoundState(SoundFileState soundFileState, ImageView soundStateView) {

        int imageResource = -1;

        switch (soundFileState) {
            case UNKNOWN:
                // Значёк будет скрыт.
                break;

            case CHECKING_NOW:
                imageResource = R.drawable.ic_list_view_sound_checking_now;
                break;

            case CHECKING_ERROR:
                imageResource = R.drawable.ic_list_view_sound_checking_error;
                break;

            case STOPPED:
            case EXISTS_BOTH:
                imageResource = R.drawable.ic_list_view_sound_exists;
                break;

            case EXISTS_LOCALLY:
                imageResource = R.drawable.ic_list_view_sound_exists_locally;
                break;

            case EXISTS_REMOTELY:
                imageResource = R.drawable.ic_list_view_sound_exists_remotely;
                break;

            case NOT_EXISTS_REMOTELY:
            case NOT_EXISTS_LOCALLY:
                // Значёк будет скрыт...
                break;

            case RECORDING_NOW:
                imageResource = R.drawable.ic_list_view_sound_recording_now;
                break;

            case DOWNLOADING_NOW:
                imageResource = R.drawable.ic_list_view_sound_downloading_now;
                break;

            case DOWNLOADING_ERROR:
                imageResource = R.drawable.ic_list_view_sound_downloading_error;
                break;

            case UPLOADING_NOW:
                imageResource = R.drawable.ic_list_view_sound_uploading_now;
                break;

            case UPLOADING_ERROR:
                imageResource = R.drawable.ic_list_view_sound_uploading_error;
                break;

            case PLAYING:
                imageResource = R.drawable.ic_list_view_sound_playing;
                break;

            case PAUSED:
                imageResource = R.drawable.ic_list_view_sound_paused;
                break;

            case PLAYING_ERROR:
                imageResource = R.drawable.ic_list_view_sound_playing_error;
                break;

            default:
                EnumUtils.throwUnknownValue(soundFileState);
        }

        if (-1 == imageResource) {
            soundStateView.setVisibility(View.GONE);
        }
        else {
            soundStateView.setImageResource(imageResource);
            soundStateView.setVisibility(View.VISIBLE);
        }
    }
}
