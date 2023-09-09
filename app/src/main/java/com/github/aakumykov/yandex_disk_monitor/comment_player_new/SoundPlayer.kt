package com.github.aakumykov.yandex_disk_monitor.comment_player_new

import com.github.aakumykov.custom_exo_player.CustomExoPlayer
import com.github.aakumykov.sound_player_api.PlayerState
import com.github.aakumykov.sound_player_api.SoundItem
import com.github.aakumykov.sound_player_api.SoundPlayerCallback
import com.github.aakumykov.yandex_disk_monitor.dagger2.annotations.AppScope
import com.github.aakumykov.yandex_disk_monitor.enums.SoundFileState
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils
import javax.inject.Inject

@AppScope
class SoundPlayer @Inject constructor(
    private val customExoPlayer: CustomExoPlayer,
    private val soundStateManager: SoundStateManager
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
            PlayerState.IDLE -> soundStateManager.setSoundState(SoundFileState.STOPPED)
            PlayerState.WAITING -> soundStateManager.setSoundState(SoundFileState.UNKNOWN)
            PlayerState.PLAYING -> soundStateManager.setSoundState(SoundFileState.PLAYING)
            PlayerState.PAUSED -> soundStateManager.setSoundState(SoundFileState.PAUSED)
            PlayerState.RESUMED -> soundStateManager.setSoundState(SoundFileState.PLAYING)
            PlayerState.STOPPED -> soundStateManager.setSoundState(SoundFileState.STOPPED)
            PlayerState.ERROR -> soundStateManager.setSoundState(SoundFileState.PLAYING_ERROR)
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
