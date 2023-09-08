package com.github.aakumykov.yandex_disk_monitor.comment_player_new.sound_state

import androidx.lifecycle.LiveData
import com.github.aakumykov.yandex_disk_monitor.enums.SoundFileState

interface SoundStateProvider {
    fun getSoundState(): LiveData<SoundFileState>
}