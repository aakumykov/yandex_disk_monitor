package com.github.aakumykov.yandex_disk_monitor.comment_player_new.sound_state

import com.github.aakumykov.yandex_disk_monitor.enums.SoundFileState

interface SoundStatePublisher {
    fun publishState(state: SoundFileState)
}