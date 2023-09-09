package com.github.aakumykov.yandex_disk_monitor.comment_player_new

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.Observer
import com.github.aakumykov.yandex_disk_monitor.dagger2.annotations.AppScope
import com.github.aakumykov.yandex_disk_monitor.enums.SoundFileState
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem
import com.github.aakumykov.yandex_disk_monitor.repository.room.SoundFileDAO
import javax.inject.Inject

@AppScope
class SoundStateManager @Inject constructor(private val soundStateDAO: SoundFileDAO) {

    private val mediatorLiveData: MediatorLiveData<SoundFileState> = MediatorLiveData()
    private var currentSourceLiveData: LiveData<SoundFileState>? = null
    private var currentItem: CloudItem? = null

    init {
        Log.d("TAG", ": ")
    }

    fun setCloudItem(cloudItem: CloudItem) {

        currentItem = cloudItem

        if (null != currentSourceLiveData)
            mediatorLiveData.removeSource(currentSourceLiveData!!)

        currentSourceLiveData = soundStateDAO.getSoundFileState(cloudItem.id)

        mediatorLiveData.addSource(currentSourceLiveData!!, Observer {
            mediatorLiveData.value = it
        })
    }

    fun getSoundState(): LiveData<SoundFileState> {
        return mediatorLiveData
    }

    fun setSoundState(state: SoundFileState) {
        soundStateDAO.updateSoundFileState(currentItem!!.id, state)
    }

    fun setErrorSoundState(errorMessage: String) {
        soundStateDAO.setSoundFileError(currentItem!!.id, errorMessage)
    }
}