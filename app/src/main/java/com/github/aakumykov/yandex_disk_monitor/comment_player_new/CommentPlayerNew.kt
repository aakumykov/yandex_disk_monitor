package com.github.aakumykov.yandex_disk_monitor.comment_player_new

import androidx.lifecycle.LifecycleOwner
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


    fun prepare(cloudItem: CloudItem) {
        soundPlayer.prepare(soundRepository.hasSoundFor(cloudItem))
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


    private fun onSoundPlayerStateChanged(soundPlayerState: SoundPlayerState) {
        when (soundPlayerState) {
            SoundPlayerState.INACTIVE -> playerGUI.hide()
            SoundPlayerState.WAITING -> playerGUI.showWaiting()
            SoundPlayerState.IDLE -> playerGUI.showStopped()
            SoundPlayerState.PLAYING -> playerGUI.showPlaying()
            SoundPlayerState.PAUSED -> playerGUI.showPaused()
            SoundPlayerState.STOPPED -> playerGUI.showStopped()
            SoundPlayerState.ERROR -> playerGUI.showError(soundPlayer.getErrorMessage())
//            else -> EnumUtils.throwUnknownValue(soundPlayerState)
        }
    }

    fun activate(makeActive: Boolean) {
        if (makeActive)
            playerGUI.showStopped()
        else
            playerGUI.hide()
    }

}