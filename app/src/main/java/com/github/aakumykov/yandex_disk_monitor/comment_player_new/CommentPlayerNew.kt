package com.github.aakumykov.yandex_disk_monitor.comment_player_new

import androidx.lifecycle.LifecycleOwner
import com.github.aakumykov.sound_player_api.PlayerState
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem

class CommentPlayerNew(
    private val soundPlayer: SoundPlayer,
    private val soundRepository: SoundRepository,
    private val playerGUI: PlayerGUI,
    lifecycleOwner: LifecycleOwner
) {

    init {
        soundPlayer.getState().observe(lifecycleOwner, this::onSoundPlayerStateChanged)
    }


    fun play(cloudItem: CloudItem) {
        soundPlayer.play(soundRepository.getSoundFor(cloudItem))
    }

    fun pause() {
        soundPlayer.pause()
    }

    fun resume() {
        soundPlayer.resume()
    }

    fun stop() {
        soundPlayer.stop()
    }


    private fun onSoundPlayerStateChanged(soundPlayerState: PlayerState) {
        when (soundPlayerState) {
            PlayerState.IDLE -> playerGUI.hide()
            PlayerState.WAITING -> playerGUI.showWaiting()
            PlayerState.PLAYING -> playerGUI.showPlaying()
            PlayerState.PAUSED -> playerGUI.showPaused()
            PlayerState.RESUMED -> playerGUI.showPlaying()
            PlayerState.STOPPED -> playerGUI.showStopped()
            PlayerState.ERROR -> playerGUI.showError(soundPlayer.getErrorMessage())
        }
    }

    fun activate(makeActive: Boolean) {
        if (makeActive)
            playerGUI.showStopped()
        else
            playerGUI.hide()
    }

}