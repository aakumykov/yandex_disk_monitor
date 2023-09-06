package com.github.aakumykov.yandex_disk_monitor.comment_player_new

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.github.aakumykov.custom_exo_player.CustomExoPlayer
import com.github.aakumykov.sound_player_api.PlayerState
import com.github.aakumykov.sound_player_api.SoundItem
import com.github.aakumykov.sound_player_api.SoundPlayerCallback
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils

class SoundPlayer(private val customExoPlayer: CustomExoPlayer) : SoundPlayerCallback {

    private val state: MutableLiveData<PlayerState> = MutableLiveData(PlayerState.IDLE)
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
            publishState(PlayerState.ERROR)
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

    fun getState(): LiveData<PlayerState> = state


    override fun onPlayerStateChanged(playerState: PlayerState) {
        publishState(playerState)
    }


    private fun publishState(playerState: PlayerState) {
        state.value = playerState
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
