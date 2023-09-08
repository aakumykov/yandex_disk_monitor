package com.github.aakumykov.yandex_disk_monitor.comment_player_new

import android.util.Log
import androidx.lifecycle.LifecycleOwner
import com.github.aakumykov.yandex_disk_monitor.enums.SoundFileState

class Qwerty(private val playerView: PlayerView,
             lifecycleOwner: LifecycleOwner,
             soundStateManager: SoundStateManager) {

    private var clickListener: PlayerGUI.ClickListener? = null

    init {
        Log.d("TAG", "init")
//        soundStateManager.getSoundState().observe(lifecycleOwner) { onSoundStateChanged(it) }

    }

    private fun onSoundStateChanged(soundFileState: SoundFileState) {
/*
        when (soundFileState) {
            SoundFileState.UNKNOWN -> showAsUnknown()

            SoundFileState.DOWNLOADING_NOW -> showAsDownloading()
            SoundFileState.UPLOADING_NOW -> showAsUploading()

            SoundFileState.CHECKING_ERROR,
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
*/
    }
}