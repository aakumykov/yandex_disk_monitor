package com.github.aakumykov.yandex_disk_monitor.comment_player_new

import android.util.Log
import androidx.lifecycle.LifecycleOwner
import com.github.aakumykov.sound_player_api.PlayerState
import com.github.aakumykov.sound_player_api.SoundItem
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.observers.DisposableSingleObserver
import io.reactivex.schedulers.Schedulers

class CommentPlayerNew (
    private val soundPlayer: SoundPlayer,
    private val soundRepositoryRx: SoundRepositoryRx,
    private val playerGUI: PlayerGUI,
    lifecycleOwner: LifecycleOwner
) : PlayerGUI.ClickListener {

    private val TAG = CommentPlayerNew::class.java.simpleName
    private var currentItem: CloudItem? = null

    init {
        soundPlayer.getState().observe(lifecycleOwner, this::onSoundPlayerStateChanged)
        playerGUI.setClickListener(this);
    }

    // TODO: переименовать в prepareForItem()...
    fun setCloudItem(cloudItem: CloudItem) {
        currentItem = cloudItem

        toggleGUIvisibility(currentItem?.hasAudioComment() ?: false)
    }

    override fun onPlayPauseButtonClicked() {
        if (soundPlayer.isPaused())
            soundPlayer.resume()
        else if (soundPlayer.isPlaying())
            soundPlayer.pause()
        else {
            if (null != currentItem) {
                // TODO: должен репозиторий возвращать SoundFile или просто File?

//                soundPlayer.play(soundRepository.getSoundFor(currentItem!!))

                soundRepositoryRx.getSoundFor(currentItem!!)
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(object: DisposableSingleObserver<SoundItem>() {
                        override fun onSuccess(soundItem: SoundItem) {
                            soundPlayer.play(soundItem)
                        }

                        override fun onError(e: Throwable) {
                            // TODO: как показывать ошибку?
                            val errorMsg = ExceptionUtils.getErrorMessage(e);
                            Log.e(TAG, errorMsg, e)
                            playerGUI.showError(errorMsg)
                        }
                    })
            }
        }
    }

    override fun onStopButtonClicked() {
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

    private fun toggleGUIvisibility(isVisible: Boolean) {
        if (isVisible)
            playerGUI.showStopped()
        else
            playerGUI.hide()
    }
}
