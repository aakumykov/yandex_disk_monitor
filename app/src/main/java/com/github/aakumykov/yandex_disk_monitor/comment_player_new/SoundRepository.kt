package com.github.aakumykov.yandex_disk_monitor.comment_player_new

import com.github.aakumykov.sound_player_api.SoundItem
import com.github.aakumykov.yandex_disk_monitor.comment_player_new.sound_state.SoundStatePublisher
import com.github.aakumykov.yandex_disk_monitor.data_sources.SoundRemoteDataSource
import com.github.aakumykov.yandex_disk_monitor.file_data_source.SoundLocalDataSource2
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem
import com.github.aakumykov.yandex_disk_monitor.other.SoundFile
import java.io.File

class SoundRepository(
    private val soundLocalDataSource: SoundLocalDataSource2,
    private val soundRemoteDataSource: SoundRemoteDataSource,
    private val soundStatePublisher: SoundStatePublisher,
    private val tempFileHelper: TempFileHelper
) {

    fun hasSoundFor(cloudItem: CloudItem): Boolean {
        if (soundLocalDataSource.hasFileFor(cloudItem))
            return true
        else
            return soundRemoteDataSource.hasFileFor(cloudItem)
    }


    fun getSoundFor(cloudItem: CloudItem): SoundItem? {

        val file: File? =
            if (soundLocalDataSource.hasFileFor(cloudItem)) {
                soundLocalDataSource.getFileFor(cloudItem)
            }
            else if (soundRemoteDataSource.hasFileFor(cloudItem)) {
                val tempFile = tempFileHelper.tempFileFor(cloudItem)
                soundRemoteDataSource.getSoundFile(cloudItem.id, tempFile)
                soundLocalDataSource.putFile(tempFile, cloudItem)
            }
        else
            return null

        return SoundFile(
            cloudItem.id,
            cloudItem.name,
            file
        )
    }
}
