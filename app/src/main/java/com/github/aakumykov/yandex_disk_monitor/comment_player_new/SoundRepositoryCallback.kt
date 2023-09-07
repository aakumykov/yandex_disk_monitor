package com.github.aakumykov.yandex_disk_monitor.comment_player_new

import com.github.aakumykov.sound_player_api.SoundItem

interface SoundRepositoryCallback {
    fun onSoundGetSuccess(soundItem: SoundItem?)
    fun onSoundGetError(throwable: Throwable?)
}