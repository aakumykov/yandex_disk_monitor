package com.github.aakumykov.yandex_disk_monitor.repository.room;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Query;

import com.github.aakumykov.yandex_disk_monitor.config.ErrorCountConfig;
import com.github.aakumykov.yandex_disk_monitor.model.ImageInfo;

import java.util.List;

@Dao
public abstract class ImageInfoDAO {

    private final static String QUERY_BASE = "SELECT " +
            "name, " +
            "id, " +
            "download_link, " +
            "file_name, " +
            "image_state, " +
            "image_file_path, " +
            "image_error, " +
            "image_error_count " +
            "FROM cloud_items " +
            "WHERE is_dir = 0 ";

    @Query(QUERY_BASE + "AND id = :itemId")
    public abstract LiveData<ImageInfo> getImageInfoLiveData(String itemId);

    @Query(QUERY_BASE +
            "AND download_link != 'null' " +
            "AND image_state IN ('IDLE','ERROR') " +
            "AND image_error_count < " + ErrorCountConfig.IMAGE_ERROR_LIMIT +
            " LIMIT :limit")
    public abstract LiveData<List<ImageInfo>> getItemsWithoutImageLiveData(int limit);
}
