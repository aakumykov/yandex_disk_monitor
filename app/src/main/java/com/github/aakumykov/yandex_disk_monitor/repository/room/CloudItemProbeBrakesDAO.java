package com.github.aakumykov.yandex_disk_monitor.repository.room;

import androidx.room.Dao;
import androidx.room.Query;

@Dao
public abstract class CloudItemProbeBrakesDAO {

    @Query("UPDATE cloud_items SET image_state = 'ERROR' WHERE id = :itemId")
    public abstract void probeBreakImage(String itemId);

    @Query("UPDATE cloud_items SET preview_state = 'ERROR' WHERE id = :itemId")
    public abstract void probeBreakPreview(String itemId);

    @Query("UPDATE cloud_items SET download_link_state = 'ERROR' WHERE id = :itemId")
    public abstract void probeBreakDownloadLink(String itemId);
}
