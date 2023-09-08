package com.github.aakumykov.yandex_disk_monitor.comment_player_new

import android.util.Log
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem

class CommentPlayerNew (
    private val soundPlayer: SoundPlayer,
    private val soundRepositoryRx: SoundRepositoryRx,
    private val soundStateManager: SoundStateManager,
    private val playerGUI: PlayerGUI
) : PlayerGUI.ClickListener
{
    private var currentItem: CloudItem? = null
    private val TAG = CommentPlayerNew::class.java.simpleName

    init {
        playerGUI.setClickListener(this)
    }

    fun setCloudItem(cloudItem: CloudItem) {
        currentItem = cloudItem
        soundStateManager.setCloudItem(cloudItem)
        playerGUI.prepare()
    }

    override fun onPlayPauseButtonClicked() {

        Log.d(TAG, "onPlayPauseButtonClicked: ")

        /*if (soundPlayer.isPaused())
            soundPlayer.resume()
        else if (soundPlayer.isPlaying())
            soundPlayer.pause()
        else {
            if (null != currentItem) {
                // TODO: должен репозиторий возвращать SoundFile или просто File?

                // TODO: инкапсулировать подписку в плеер?
                soundRepositoryRx.getSoundFor(currentItem!!)
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(object: DisposableSingleObserver<SoundItem>() {
                        override fun onSuccess(soundItem: SoundItem) {
                            soundPlayer.play(soundItem)
                        }

                        // FIXME: как показывать ошибку?
                        override fun onError(e: Throwable) {
                            val errorMsg = ExceptionUtils.getErrorMessage(e);
                            Log.e(TAG, errorMsg, e)
                            playerGUI.showAsError()
                        }
                    })
            }
        }*/
    }

    override fun onStopButtonClicked() {
        soundPlayer.stop()
    }
}
