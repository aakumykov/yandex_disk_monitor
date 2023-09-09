package com.github.aakumykov.yandex_disk_monitor.comment_player_new

import com.github.aakumykov.sound_player_api.SoundItem
import com.github.aakumykov.yandex_disk_monitor.data_sources.SoundRemoteDataSource
import com.github.aakumykov.yandex_disk_monitor.enums.SoundFileState
import com.github.aakumykov.yandex_disk_monitor.file_data_source.SoundLocalDataSource2
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem
import com.github.aakumykov.yandex_disk_monitor.other.SoundFile
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils
import java.io.File
import javax.inject.Inject

class SoundRepository @Inject constructor(
    private val soundLocalDataSource: SoundLocalDataSource2,
    private val soundRemoteDataSource: SoundRemoteDataSource,
    private val soundStateManager: SoundStateManager,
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
                try {
                    soundStateManager.setSoundState(SoundFileState.DOWNLOADING_NOW)
                    soundRemoteDataSource.getSoundFile(cloudItem.id, tempFile)

                    val file = soundLocalDataSource.putFile(tempFile, cloudItem)
                    soundStateManager.setSoundState(SoundFileState.EXISTS_LOCALLY)
                    file

                } catch (e: java.lang.Exception) {
                    soundStateManager.setErrorSoundState(ExceptionUtils.getErrorMessage(e))
                    return null
                }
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
