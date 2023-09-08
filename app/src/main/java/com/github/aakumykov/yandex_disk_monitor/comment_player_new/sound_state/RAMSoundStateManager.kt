package com.github.aakumykov.yandex_disk_monitor.comment_player_new.sound_state

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.github.aakumykov.yandex_disk_monitor.enums.SoundFileState

class RAMSoundStateManager : SoundStateProvider, SoundStatePublisher {

    private val state = MutableLiveData<SoundFileState>()

    init {
        Log.d("","")
    }

    override fun getSoundState(): LiveData<SoundFileState> = state

    override fun publishState(state: SoundFileState) {
        this.state.value = state
    }
}