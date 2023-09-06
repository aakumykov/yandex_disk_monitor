package com.github.aakumykov.yandex_disk_monitor.comment_player_new

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.github.aakumykov.custom_exo_player.CustomExoPlayer
import com.github.aakumykov.sound_player_api.PlayerState
import com.github.aakumykov.sound_player_api.SoundItem
import com.github.aakumykov.sound_player_api.SoundPlayerCallback
import com.github.aakumykov.yandex_disk_monitor.utils.EnumUtils
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils

class SoundPlayer(private val customExoPlayer: CustomExoPlayer) : SoundPlayerCallback {

    private val state: MutableLiveData<SoundPlayerState> = MutableLiveData(SoundPlayerState.INACTIVE)
    private var lastError: Throwable? = null

    init {
        customExoPlayer.addCallback(this)
    }


    fun play(soundItem: SoundItem?) {
        if (null != soundItem) {
            customExoPlayer.play(soundItem)
        }
        else {
            setError(IllegalArgumentException("File is null"))
            publishState(SoundPlayerState.ERROR)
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

    fun getState(): LiveData<SoundPlayerState> = state


    override fun onPlayerStateChanged(playerState: PlayerState) {
        when (playerState) {
            PlayerState.IDLE -> publishState(SoundPlayerState.IDLE)
            PlayerState.WAITING -> publishState(SoundPlayerState.WAITING)
            PlayerState.PLAYING -> publishState(SoundPlayerState.PLAYING)
            PlayerState.PAUSED -> publishState(SoundPlayerState.PAUSED)
            PlayerState.RESUMED -> publishState(SoundPlayerState.PLAYING)
            PlayerState.STOPPED -> publishState(SoundPlayerState.STOPPED)
            PlayerState.ERROR -> publishState(SoundPlayerState.ERROR)
            else -> EnumUtils.throwUnknownValue(playerState)
        }
    }


    private fun publishState(soundPlayerState: SoundPlayerState) {
        state.value = soundPlayerState
    }

    private fun setError(throwable: Throwable) {
        lastError = throwable
    }

    fun getErrorMessage(): String {
        return ExceptionUtils.getErrorMessage(lastError)
    }

    fun prepare(soundExists: Boolean) {
        if (soundExists)
            publishState(SoundPlayerState.IDLE)
        else
            publishState(SoundPlayerState.INACTIVE)
    }
}
