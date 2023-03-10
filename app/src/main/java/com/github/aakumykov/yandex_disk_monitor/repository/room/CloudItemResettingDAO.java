package com.github.aakumykov.yandex_disk_monitor.repository.room;

import androidx.room.Dao;
import androidx.room.Query;

@Dao
public interface CloudItemResettingDAO {

    @Query("UPDATE cloud_items SET " +
            "download_link = null, " +
            "download_link_state = 'IDLE', " +
            "download_link_error = null, " +
            "download_link_error_count = 0 " +
            "WHERE id = :itemId")
    void resetDownloadLinkState(String itemId);

    @Query("UPDATE cloud_items SET " +
            "image_file_path = null, " +
            "image_state = 'IDLE', " +
            "image_error = null, " +
            "image_error_count = 0 " +
            "WHERE id = :itemId")
    void resetImageState(String itemId);
}
