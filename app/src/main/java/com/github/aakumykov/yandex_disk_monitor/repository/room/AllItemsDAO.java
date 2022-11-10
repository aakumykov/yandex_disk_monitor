package com.github.aakumykov.yandex_disk_monitor.repository.room;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Query;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

import java.util.List;

import io.reactivex.Single;

@Dao
public interface AllItemsDAO {

    @Query("SELECT * FROM cloud_items ORDER BY c_time ASC LIMIT :limit")
    LiveData<List<CloudItem>> getAllItemsFromOldToNew(int limit);

    @Query("SELECT * FROM cloud_items ORDER BY c_time DESC LIMIT :limit")
    LiveData<List<CloudItem>> getAllItemsFromNewToOld(int limit);


    @Query("SELECT * FROM cloud_items WHERE c_time <= :fromCTime ORDER BY c_time DESC LIMIT :limit")
    Single<List<CloudItem>> getItemsOlderThan(long fromCTime, int limit);

    @Query("SELECT COUNT(name) FROM cloud_items")
    int getItemsCount();
}
