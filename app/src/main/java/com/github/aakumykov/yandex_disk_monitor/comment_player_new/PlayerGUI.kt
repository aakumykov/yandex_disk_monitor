package com.github.aakumykov.yandex_disk_monitor.comment_player_new

import android.view.View
import androidx.annotation.DrawableRes
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.Observer
import com.github.aakumykov.yandex_disk_monitor.R
import com.github.aakumykov.yandex_disk_monitor.enums.SoundFileState
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

class PlayerGUI @AssistedInject constructor(
    @Assisted private val playerView: PlayerView,
    @Assisted private var lifecycleOwner: LifecycleOwner,
    private var soundStateManager: SoundStateManager
) {

    private var clickListener: ClickListener? = null

    init {
        playerView.getPlayPauseButton().setOnClickListener {
            clickListener?.onPlayPauseButtonClicked()
        }

        playerView.getStopButton().setOnClickListener {
            clickListener?.onStopButtonClicked()
        }
    }

    fun prepare() {
        soundStateManager.getSoundState().observe(lifecycleOwner, Observer(){
            onSoundStateChanged(it)
        })
    }

    private fun onSoundStateChanged(soundFileState: SoundFileState) {
        when (soundFileState) {
            SoundFileState.UNKNOWN -> showAsUnknown()

            SoundFileState.DOWNLOADING_NOW -> showAsDownloading()
            SoundFileState.UPLOADING_NOW -> showAsUploading()

            SoundFileState.CHECKING_NOW -> showAsCheckingNow()
            SoundFileState.CHECKING_ERROR -> showAsCheckingError()

            SoundFileState.DOWNLOADING_ERROR,
            SoundFileState.UPLOADING_ERROR,
            SoundFileState.PLAYING_ERROR -> showAsError()

            SoundFileState.PLAYING -> showAsPlaying()
            SoundFileState.PAUSED -> showAsPaused()

            SoundFileState.STOPPED,
            SoundFileState.EXISTS_BOTH,
            SoundFileState.EXISTS_LOCALLY -> showAsStopped()

            SoundFileState.EXISTS_REMOTELY -> showAsRemote()

            else -> hideGUICompletely()
        }
    }

    private fun showAsCheckingNow() {
        showPlayPauseButton(R.drawable.ic_image_view_player_unknown)
        hideStopButton()
    }

    // FIXME: более адекватную икноку
    private fun showAsCheckingError() {
        showPlayPauseButton(R.drawable.ic_image_view_player_unknown)
        hideStopButton()
    }

    private fun showAsDownloading() {
        showPlayPauseButton(R.drawable.ic_image_view_sound_state_downloading)
        hideStopButton()
    }

    private fun showAsUnknown() {
        showPlayPauseButton(R.drawable.ic_image_view_player_unknown)
        hideStopButton()
    }

    private fun showAsUploading() {
        showPlayPauseButton(R.drawable.ic_image_view_sound_state_uploading)
        hideStopButton()
    }

    private fun showAsRemote() {
        showPlayPauseButton(R.drawable.ic_image_view_sound_state_exists_remotely)
        hideStopButton()
    }

    /*fun showAsWaiting() {
        setPlayPauseIcon(R.drawable.ic_player_waiting)
        hideStopButton()
    }*/

    private fun showAsStopped() {
        setPlayPauseIcon(R.drawable.ic_player_play)
        hideStopButton()
    }

    private fun showAsPlaying() {
        setPlayPauseIcon(R.drawable.ic_player_pause)
        showStopButton()
    }

    private fun showAsPaused() {
        setPlayPauseIcon(R.drawable.ic_player_resume)
        showStopButton()
    }

    private fun showAsError() {
        setPlayPauseIcon(R.drawable.ic_player_error)
        hideStopButton()
    }

    private fun hideGUICompletely() {
        hidePlayPauseButton()
        hideStopButton()
    }



    private fun showPlayPauseButton(@DrawableRes drawableRes: Int) {
        playerView.getPlayPauseButton().setImageResource(drawableRes)
        showView(playerView.getPlayPauseButton())
    }

    private fun hidePlayPauseButton() {
        playerView.getPlayPauseButton().setImageResource(0)
        hideView(playerView.getPlayPauseButton())
    }


    private fun showStopButton() {
        showView(playerView.getStopButton())
    }

    private fun hideStopButton() {
        hideView(playerView.getStopButton())
    }


    private fun showView(view: View?) {
        view?.visibility = View.VISIBLE
    }

    private fun hideView(view: View?) {
        view?.visibility = View.GONE
    }


    private fun setPlayPauseIcon(drawableRes: Int) {
        playerView.getPlayPauseButton().setImageResource(drawableRes)
        showView(playerView.getPlayPauseButton())
    }

    fun setClickListener(clickListener: ClickListener?) {
        this.clickListener = clickListener
    }

    /*private fun subscribeToPlayerState() {
        if (null == this.playerState) {
            this.playerState = soundStateProvider.getSoundStateFor()
            this.playerState!!.observe(lifecycleOwner, this::onSoundStateChanged)
        }
    }*/

    interface ClickListener {
        fun onPlayPauseButtonClicked()
        fun onStopButtonClicked()
    }
}