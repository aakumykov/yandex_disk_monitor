package com.github.aakumykov.yandex_disk_monitor.repository.room;

import androidx.room.Dao;
import androidx.room.Query;

@Dao
public interface CloudItemErrorSettingDAO {

    @Query("UPDATE cloud_items SET " +
            "preview_state = 'ERROR', " +
            "preview_error = :errorMsg, " +
            "preview_error_count = preview_error_count + 1 " +
            "WHERE id = :itemId")
    void setPreviewError(String itemId, String errorMsg);
}
