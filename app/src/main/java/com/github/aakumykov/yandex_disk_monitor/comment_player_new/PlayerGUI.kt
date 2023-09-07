package com.github.aakumykov.yandex_disk_monitor.comment_player_new

import android.view.View
import android.widget.Toast
import com.github.aakumykov.yandex_disk_monitor.R

class PlayerGUI(private val playerView: PlayerView) {

    private var clickListener: ClickListener? = null

    init {
        playerView.getPlayPauseButton().setOnClickListener {
            clickListener?.onPlayPauseButtonClicked()
        }
        playerView.getStopButton().setOnClickListener {
            clickListener?.onStopButtonClicked()
        }
    }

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

        Toast.makeText(playerView.getStopButton().context,
            errorMessage,
            Toast.LENGTH_SHORT).show();
    }

    fun hide() {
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
//        hideView(playerView.getStopButton())
        showView(playerView.getStopButton())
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

    interface ClickListener {
        fun onPlayPauseButtonClicked()
        fun onStopButtonClicked()
    }
}