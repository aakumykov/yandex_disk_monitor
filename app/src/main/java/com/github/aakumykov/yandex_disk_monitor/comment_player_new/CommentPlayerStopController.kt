package com.github.aakumykov.yandex_disk_monitor.comment_player_new

import androidx.lifecycle.LiveData
import com.github.aakumykov.yandex_disk_monitor.other.SingleLiveEvent
import javax.inject.Inject

class CommentPlayerStopController @Inject constructor() {

    private val stopEvent: SingleLiveEvent<Boolean> = SingleLiveEvent()

    fun getStopEvent(): LiveData<Boolean> = stopEvent

    fun sendStopEvent() {
        stopEvent.value = true
    }
}
