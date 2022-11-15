package com.github.aakumykov.yandex_disk_monitor.repository.room;

import androidx.room.Dao;
import androidx.room.Query;

@Dao
public interface SoundStateDAO {

    @Query("UPDATE cloud_items SET sound_state = :recState WHERE id = :id")
    void setSoundState(String id, String recState);
}
