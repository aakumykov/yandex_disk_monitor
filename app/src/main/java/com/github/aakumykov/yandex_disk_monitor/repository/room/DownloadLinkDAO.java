package com.github.aakumykov.yandex_disk_monitor.repository.room;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Query;

import com.github.aakumykov.yandex_disk_monitor.config.ErrorCountConfig;
import com.github.aakumykov.yandex_disk_monitor.model.DownloadLinkInfo;

import java.util.List;

@Dao
public abstract class DownloadLinkDAO {

    private final String QUERY_BASE =
            "SELECT " +
            "name, " +
            "id, " +
            "download_link_state, " +
            "download_link, " +
            "download_link_error, " +
//            "download_link_error_count " +
            "resource_key, " +
            "resource_path " +
            "FROM cloud_items " +
            "WHERE is_dir = 0 ";

    @Query(QUERY_BASE +
            "AND download_link_state IN ('IDLE','ERROR') " +
            "AND download_link_error_count < " + ErrorCountConfig.DOWNLOAD_LINK_ERROR_LIMIT +
            " LIMIT :limit")
    public abstract LiveData<List<DownloadLinkInfo>> getItemsWithoutDownloadLinkLiveData(int limit);

    @Query( QUERY_BASE + "AND id = :itemId")
    public abstract LiveData<DownloadLinkInfo> getDownloadLinkInfoLiveData(String itemId);
}
