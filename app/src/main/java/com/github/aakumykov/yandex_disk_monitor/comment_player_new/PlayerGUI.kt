package com.github.aakumykov.yandex_disk_monitor.comment_player_new

import android.view.View
import android.widget.Toast
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LiveData
import com.github.aakumykov.yandex_disk_monitor.R
import com.github.aakumykov.yandex_disk_monitor.comment_player_new.sound_state.SoundStateProvider
import com.github.aakumykov.yandex_disk_monitor.enums.SoundFileState

class PlayerGUI(private val playerView: PlayerView,
                private val lifecycleOwner: LifecycleOwner,
                private val soundStateProvider: SoundStateProvider) {

    private var playerState: LiveData<SoundFileState>? = null
    private var clickListener: ClickListener? = null

    init {
//        subscribeToPlayerState()

        playerView.getPlayPauseButton().setOnClickListener {
            clickListener?.onPlayPauseButtonClicked()
        }

        playerView.getStopButton().setOnClickListener {
            clickListener?.onStopButtonClicked()
        }
    }

    private fun onSoundStateChanged(soundFileState: SoundFileState) {
        when (soundFileState) {
            SoundFileState.UNKNOWN -> showAsStopped()
            SoundFileState.DOWNLOADING_NOW -> showAsWaiting()
            SoundFileState.DOWNLOADING_ERROR -> showAsError("Downloading error")
            SoundFileState.STOPPED -> showAsStopped()
            SoundFileState.PLAYING -> showAsPlaying()
            SoundFileState.PAUSED -> showAsPaused()
            SoundFileState.PLAYING_ERROR -> showAsError("Playing error")
            else -> hideCompletely()
        }
    }

    fun showAsWaiting() {
        hideStopButton()
        setPlayPauseIcon(R.drawable.ic_player_waiting)
        showPlayPauseButton()
    }

    fun showAsStopped() {
        hideStopButton()
        setPlayPauseIcon(R.drawable.ic_player_play)
        showPlayPauseButton()
    }

    fun showAsPlaying() {
        showStopButton()
        setPlayPauseIcon(R.drawable.ic_player_pause)
        showPlayPauseButton()
    }

    fun showAsPaused() {
        showStopButton()
        setPlayPauseIcon(R.drawable.ic_player_resume)
        showPlayPauseButton()
    }

    fun showAsError(errorMessage: String) {
        hideStopButton()
        setPlayPauseIcon(R.drawable.ic_player_error)
        showPlayPauseButton()

        Toast.makeText(playerView.getStopButton().context,
            errorMessage,
            Toast.LENGTH_SHORT).show();
    }

    fun hideCompletely() {
        hidePlayPauseButton();
        hideStopButton();
    }



    private fun showPlayPauseButton() {
        showView(playerView.getPlayPauseButton())
    }

    private fun hidePlayPauseButton() {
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
    }

    fun setClickListener(clickListener: ClickListener?) {
        this.clickListener = clickListener
    }

    fun prepare() {
        subscribeToPlayerState()
    }

    private fun subscribeToPlayerState() {
        if (null == this.playerState) {
            this.playerState = soundStateProvider.getSoundState();
            this.playerState!!.observe(lifecycleOwner, this::onSoundStateChanged)
        }
    }

    interface ClickListener {
        fun onPlayPauseButtonClicked()
        fun onStopButtonClicked()
    }
}