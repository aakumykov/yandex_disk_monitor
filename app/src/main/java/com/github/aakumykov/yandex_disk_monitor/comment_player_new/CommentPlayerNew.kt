package com.github.aakumykov.yandex_disk_monitor.comment_player_new

import android.util.Log
import com.github.aakumykov.sound_player_api.SoundItem
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.observers.DisposableSingleObserver
import io.reactivex.schedulers.Schedulers

class CommentPlayerNew @AssistedInject constructor(
    private val soundPlayer: SoundPlayer,
    private val soundRepositoryRx: SoundRepositoryRx,
    private val soundStateManager: SoundStateManager,
    @Assisted private val playerGUI: PlayerGUI,
    @Assisted private var commentPlayerStopController: CommentPlayerStopController
) : PlayerGUI.ClickListener
{
    private var currentItem: CloudItem? = null
    private val TAG = CommentPlayerNew::class.java.simpleName

    init {
        playerGUI.setClickListener(this)
        // observeForever(), потому что класс пересоздаётся.
        commentPlayerStopController.getStopEvent().observeForever {
            onStopButtonClicked()
        }
    }

    fun setCloudItem(cloudItem: CloudItem) {
        currentItem = cloudItem
        soundStateManager.setCloudItem(cloudItem)
        playerGUI.prepare()
    }

    override fun onPlayPauseButtonClicked() {

        /*soundRepositoryRx.getSoundFor(currentItem!!)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(object: DisposableSingleObserver<SoundItem>() {
                override fun onSuccess(soundItem: SoundItem) {
//                    soundPlayer.play(soundItem)
                }

                // FIXME: как показывать ошибку?
                override fun onError(e: Throwable) {
                    val errorMsg = ExceptionUtils.getErrorMessage(e);
                    Log.e(TAG, errorMsg, e)
                }
            })*/

        if (soundPlayer.isPaused())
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
                        }
                    })
            }
        }
    }

    override fun onStopButtonClicked() {
        soundPlayer.stop()
    }
}
