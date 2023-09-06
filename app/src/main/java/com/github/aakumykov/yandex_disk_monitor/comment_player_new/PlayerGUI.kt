package com.github.aakumykov.yandex_disk_monitor.comment_player_new

import android.view.View
import com.github.aakumykov.yandex_disk_monitor.R

class PlayerGUI(private val playerView: PlayerView) {

    fun showWaiting() {
        hideStopButton()
        setPlayPauseIcon(R.drawable.ic_player_waiting)
        showPlayPauseButton()
    }

    fun showStopped() {
        hideStopButton()
        setPlayPauseIcon(R.drawable.ic_player_play)
        showPlayPauseButton()
    }

    fun showPlaying() {
        showStopButton()
        setPlayPauseIcon(R.drawable.ic_player_pause)
        showPlayPauseButton()
    }

    fun showPaused() {
        showStopButton()
        setPlayPauseIcon(R.drawable.ic_player_resume)
        showPlayPauseButton()
    }

    fun showError(errorMessage: String) {
        hideStopButton()
        setPlayPauseIcon(R.drawable.ic_player_error)
        showPlayPauseButton()
    }

    fun hide() {
        hidePlayPauseButton();
        hideStopButton();
    }


    private fun hidePlayPauseButton() {
        hideView(playerView.getPlayPauseButton())
    }

    private fun hideView(view: View?) {
        view?.visibility = View.GONE
    }

    private fun showView(view: View?) {
        view?.visibility = View.VISIBLE
    }

    private fun hideStopButton() {
        hideView(playerView.getStopButton())
    }

    private fun showPlayPauseButton() {
        showView(playerView.getPlayPauseButton())
    }

    private fun setPlayPauseIcon(drawableRes: Int) {
        playerView.getPlayPauseButton().setImageResource(drawableRes)
    }

    private fun showStopButton() {
        showView(playerView.getStopButton())
    }
}