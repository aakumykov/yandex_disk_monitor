package com.github.aakumykov.yandex_disk_monitor;

import androidx.room.Dao;
import androidx.room.Query;

import com.github.aakumykov.yandex_disk_monitor.enums.SoundFileState;

@Dao
public interface SoundFileStateDAO {

    @Query("UPDATE cloud_items SET sound_file_state = :state WHERE id = :itemId")
    void updateSoundFileState(String itemId, SoundFileState state);
}
