package com.github.aakumykov.yandex_disk_monitor.cloud_items.room;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.github.aakumykov.yandex_disk_monitor.cloud_items.room.entities.CloudItem;

import java.util.List;

import io.reactivex.Completable;

@Dao
public abstract class CloudItemsDAO {

    @Query("SELECT * FROM cloud_items ORDER BY cTime DESC")
    public abstract LiveData<List<CloudItem>> getAllItems();

    @Query("SELECT * FROM cloud_items WHERE cTime > :fromDate")
    public abstract LiveData<List<CloudItem>> getNewItems(long fromDate);


    @Insert
    public abstract Completable addItem(CloudItem cloudItem);

    @Update
    public abstract Completable updateItem(CloudItem cloudItem);

    @Query("SELECT * FROM cloud_items WHERE id = :id")
    public abstract boolean hasItem(String id);



    @Insert
    public abstract Completable addItemList(List<CloudItem> list);

    public Completable updateOrAddItems(List<CloudItem> cloudItemList) {
        return Completable.create(emitter -> {
            for (CloudItem cloudItem : cloudItemList) {
                if (hasItem(cloudItem.id))
                    updateItem(cloudItem);
                else
                    addItem(cloudItem);
            }
        });
    }
}
