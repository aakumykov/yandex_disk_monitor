package com.github.aakumykov.yandex_disk_monitor.item_video_player

import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.github.aakumykov.yandex_disk_monitor.data_sources.VideoLocalDataSource
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.MediaMetadata
import com.google.android.exoplayer2.PlaybackException
import com.google.android.exoplayer2.Player
import com.google.android.exoplayer2.ui.StyledPlayerView
import java.io.File
import java.io.FileNotFoundException

class ItemVideoPlayerKt(
    val videoLocalDataSource: VideoLocalDataSource,
    val exoPlayer: ExoPlayer
) : Player.Listener {
    private val _tag = ItemVideoPlayer::class.java.simpleName
    private var _currentItem : CloudItem? = null
    private val _errorList: MutableList<PlaybackException?> = mutableListOf()
    private val _itemPlayerStateMutableLiveData = MutableLiveData(ItemPlayerState.IDLE)

    init {
        exoPlayer.addListener(this)
    }

    // Главные методы
    fun play(cloudItem: CloudItem) {
        _currentItem = cloudItem
        try {
            val videoFile: File = videoLocalDataSource.getFileFor(cloudItem)
            exoPlayer.playWhenReady = true
            exoPlayer.setMediaItem(createMediaItem(cloudItem, videoFile))
        } catch (e: FileNotFoundException) {
            sendErrorState(cloudItem, e)
        }
    }

    fun getPlayerStateLiveData(): LiveData<ItemPlayerState?> {
        return _itemPlayerStateMutableLiveData
    }

    fun bindPlayerToView(styledPlayerView: StyledPlayerView) {
        styledPlayerView.player = exoPlayer
    }

    fun unbindPlayerFromView(styledPlayerView: StyledPlayerView) {
        styledPlayerView.player = null
    }

    fun getError(): String {
        val sb = StringBuilder()
        for (error in _errorList) {
            sb.append(ExceptionUtils.getErrorMessage(error))
            sb.append("\n")
        }
        return sb.toString()
    }

    fun release() {
        exoPlayer.release()
    }


    // Методы создания MediaItem
    private fun createMediaItem(cloudItem: CloudItem, videoFile: File): MediaItem {
        return MediaItem.Builder()
            .setUri(Uri.fromFile(videoFile))
            .setMediaMetadata(createMediaMetadata(cloudItem))
            .build()
    }

    private fun createMediaMetadata(cloudItem: CloudItem): MediaMetadata {
        return MediaMetadata.Builder()
            .setTitle(cloudItem.name)
            .build()
    }


    // Методы отправки статуса
    private fun sendState(itemPlayerState: ItemPlayerState) {
        _itemPlayerStateMutableLiveData.setValue(itemPlayerState)
    }

    private fun sendErrorState(cloudItem: CloudItem?, e: Exception?) {
        sendState(ItemPlayerState.ERROR)
    }


    // Методы Player.Listener
    override fun onPlaybackStateChanged(playbackState: Int) {
        when (playbackState) {
            Player.STATE_IDLE -> sendState(ItemPlayerState.IDLE)
            Player.STATE_BUFFERING -> sendState(ItemPlayerState.BUSY)
            Player.STATE_READY -> sendState(ItemPlayerState.PLAYING)
            Player.STATE_ENDED -> sendState(ItemPlayerState.STOPPED)
            else -> logW(_tag, "onPlaybackStateChanged(), unknown player state: $playbackState")
        }

    }

    override fun onIsPlayingChanged(isPlaying: Boolean) {
        super.onIsPlayingChanged(isPlaying)
    }

    override fun onPlayerError(error: PlaybackException) {
        processErrorAndSendErrorState(error)
    }

    override fun onPlayerErrorChanged(error: PlaybackException?) {
        processErrorAndSendErrorState(error)
    }

    private fun processErrorAndSendErrorState(error: PlaybackException?) {
        _errorList.add(error)
        logE(_tag, ExceptionUtils.getErrorMessage(error), error)
        sendErrorState(_currentItem, error)
    }


    private fun logE(_tag: String, text: String, e: java.lang.Exception?) {
        android.util.Log.e(_tag, text, e)
    }

    private fun logW(_tag: String, text: String) {
        android.util.Log.w(_tag, text)
    }
}