package com.github.aakumykov.yandex_disk_monitor.repository.room;

import androidx.room.Dao;
import androidx.room.Query;

@Dao
public interface CloudItemRecorderDAO {

    @Query("UPDATE cloud_items SET sound_file_state = 'DOWNLOADING_NOW' WHERE id = :id")
    void markItemIsRecording(String id);
}
