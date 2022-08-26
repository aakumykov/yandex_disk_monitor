package com.github.aakumykov.yandex_disk_monitor.cloud_items.room.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.github.aakumykov.yandex_disk_monitor.cloud_items.model.CloudItem;

import java.util.List;

@Dao
public abstract class CloudItemsDAO {

    @Query("SELECT * FROM cloud_items")
    public abstract LiveData<List<CloudItem>> getAllItems();

    @Query("SELECT EXISTS(SELECT * FROM cloud_items WHERE id = :id)")
    public abstract boolean hasItem(String id);

    // TODO: RxJava
    // TODO: allowMainThreadQueries

    @Insert
    public abstract void addItem(CloudItem cloudItem);

    @Update
    public abstract void update(CloudItem cloudItem);

    public boolean itemIsChanged(CloudItem cloudItem) {
        return hasItemWithIdAndMTime(cloudItem.id, cloudItem.mTime);
    }

    @Query("SELECT EXISTS(SELECT * FROM cloud_items WHERE id = :id AND mTime = :mTime)")
    protected abstract boolean hasItemWithIdAndMTime(String id, long mTime);
}
