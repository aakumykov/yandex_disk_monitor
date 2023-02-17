package com.github.aakumykov.yandex_disk_monitor;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Query;

import com.github.aakumykov.yandex_disk_monitor.enums.SoundFileState;
import com.github.aakumykov.yandex_disk_monitor.model.SoundFileInfo;

@Dao
public interface SoundFileStateDAO {

    @Query("UPDATE cloud_items SET sound_file_state = :state WHERE id = :itemId")
    void updateSoundFileState(String itemId, SoundFileState state);

    @Query("SELECT name, id, sound_file_state FROM cloud_items WHERE id = :itemId")
    LiveData<SoundFileInfo> getSoundFileInfoAsLiveData(String itemId);
}
