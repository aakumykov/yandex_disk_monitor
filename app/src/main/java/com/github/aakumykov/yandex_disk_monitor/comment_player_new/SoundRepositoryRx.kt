package com.github.aakumykov.yandex_disk_monitor.comment_player_new

import com.github.aakumykov.sound_player_api.SoundItem
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem
import io.reactivex.Single
import javax.inject.Inject

class SoundRepositoryRx @Inject constructor(private val soundRepository: SoundRepository) {

    fun hasSoundFor(cloudItem: CloudItem): Single<Boolean> {
        return Single.fromCallable {
            soundRepository.hasSoundFor(cloudItem)
        }
    }

    fun getSoundFor(cloudItem: CloudItem): Single<SoundItem?> {
        return Single.fromCallable {
            soundRepository.getSoundFor(cloudItem)
        }
    }
}