package com.github.aakumykov.yandex_disk_monitor.cloud_items.room;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.github.aakumykov.yandex_disk_monitor.cloud_items.room.entities.CloudItem;

import java.util.List;

@Dao
public abstract class CloudItemsDAO {

    @Query("SELECT * FROM items ORDER BY cTime DESC")
    public abstract LiveData<List<CloudItem>> getAllItems();

    @Query("SELECT * FROM items WHERE cTime > :fromDate")
    public abstract LiveData<List<CloudItem>> getNewItems(long fromDate);


    @Insert
    public abstract void addItem(CloudItem cloudItem);
}
