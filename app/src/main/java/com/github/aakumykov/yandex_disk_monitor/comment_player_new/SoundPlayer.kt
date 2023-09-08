package com.github.aakumykov.yandex_disk_monitor.comment_player_new

import com.github.aakumykov.custom_exo_player.CustomExoPlayer
import com.github.aakumykov.sound_player_api.PlayerState
import com.github.aakumykov.sound_player_api.SoundItem
import com.github.aakumykov.sound_player_api.SoundPlayerCallback
import com.github.aakumykov.yandex_disk_monitor.comment_player_new.sound_state.SoundStatePublisher
import com.github.aakumykov.yandex_disk_monitor.enums.SoundFileState
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils

class SoundPlayer(private val customExoPlayer: CustomExoPlayer,
                  private val soundStatePublisher: SoundStatePublisher
                  ) : SoundPlayerCallback
{
    private var lastError: Throwable? = null

    init {
        customExoPlayer.addCallback(this)
    }


    fun play(soundItem: SoundItem?) {
        if (null != soundItem) {
            customExoPlayer.play(soundItem)
        }
        else {
            setError(IllegalArgumentException("SoundItem is null"))
            onPlayerStateChanged(PlayerState.ERROR)
        }
    }

    fun pause() {
        customExoPlayer.pause()
    }

    fun resume() {
        customExoPlayer.resume()
    }

    fun stop() {
        customExoPlayer.stop()
    }


    override fun onPlayerStateChanged(playerState: PlayerState) {
        when (playerState) {
            PlayerState.IDLE -> soundStatePublisher.publishState(SoundFileState.STOPPED)
            PlayerState.WAITING -> soundStatePublisher.publishState(SoundFileState.UNKNOWN)
            PlayerState.PLAYING -> soundStatePublisher.publishState(SoundFileState.PLAYING)
            PlayerState.PAUSED -> soundStatePublisher.publishState(SoundFileState.PAUSED)
            PlayerState.RESUMED -> soundStatePublisher.publishState(SoundFileState.PLAYING)
            PlayerState.STOPPED -> soundStatePublisher.publishState(SoundFileState.STOPPED)
            PlayerState.ERROR -> soundStatePublisher.publishState(SoundFileState.PLAYING_ERROR)
        }
    }

    private fun setError(throwable: Throwable) {
        lastError = throwable
    }

    fun getErrorMessage(): String {
        return ExceptionUtils.getErrorMessage(lastError)
    }

    fun isPlaying(): Boolean {
        return customExoPlayer.isPlaying
    }

    fun isPaused(): Boolean {
        return customExoPlayer.isPaused
    }
}
