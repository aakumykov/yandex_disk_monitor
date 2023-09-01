package com.github.aakumykov.yandex_disk_monitor.repository.room;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Query;

import com.github.aakumykov.yandex_disk_monitor.enums.SoundFileState;
import com.github.aakumykov.yandex_disk_monitor.model.SoundFileInfo;

@Dao
public interface SoundFileDAO {

    @Query("UPDATE cloud_items SET sound_file_state = :state WHERE id = :itemId")
    void updateSoundFileState(String itemId, SoundFileState state);

    @Query("SELECT name, id, sound_file_state FROM cloud_items WHERE id = :itemId")
    LiveData<SoundFileInfo> getSoundFileInfoAsLiveData(String itemId);

    @Query("UPDATE cloud_items SET sound_file_error = :errorMsg, sound_file_state = 'PLAYING_ERROR' WHERE id = :itemId")
    void setSoundFileError(String itemId, String errorMsg);

    @Query("SELECT sound_file_state FROM cloud_items WHERE id = :itemId")
    LiveData<SoundFileState> getSoundFileState(String itemId);
}
