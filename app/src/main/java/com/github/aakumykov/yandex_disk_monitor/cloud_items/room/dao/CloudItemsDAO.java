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

    @Query("SELECT EXISTS(SELECT 1 FROM cloud_items WHERE name = :name)")
    public abstract boolean hasItem(String name);

    // TODO: RxJava
    // TODO: allowMainThreadQueries

    @Insert
    public abstract void addItem(CloudItem cloudItem);

    @Update
    public abstract void update(CloudItem cloudItem);

    public boolean itemIsChanged(CloudItem cloudItem) {
        return hasItemWithIdAndMTime(cloudItem.name, cloudItem.mTime);
    }

    @Query("SELECT EXISTS(SELECT * FROM cloud_items WHERE name = :name AND mTime = :mTime)")
    protected abstract boolean hasItemWithIdAndMTime(String name, long mTime);

    @Query("DELETE FROM cloud_items")
    public abstract void deleteAllItems();

    @Query("UPDATE cloud_items SET errorMessage = :errorMessage WHERE name = :name")
    public abstract void markAsError(String name, String errorMessage);

    @Query("UPDATE cloud_items SET downloadURL = :downloadURL, errorMessage = NULL WHERE name = :name")
    public abstract void markAsDownloadURL(String name, String downloadURL);
}
