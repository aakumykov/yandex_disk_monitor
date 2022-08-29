package com.github.aakumykov.yandex_disk_monitor.room.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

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

    @Query("SELECT EXISTS(SELECT * FROM cloud_items WHERE name = :name AND m_time = :mTime)")
    protected abstract boolean hasItemWithIdAndMTime(String name, long mTime);

    @Query("DELETE FROM cloud_items")
    public abstract void deleteAllItems();



    @Query("UPDATE cloud_items SET state = :state WHERE name = :name")
    protected abstract void setState(String name, CloudItem.State state);

    @Query("UPDATE cloud_items SET session_id = :sessionId WHERE name = :name")
    protected abstract void setSessionId(String name, String sessionId);

    @Query("UPDATE cloud_items SET error_message = :errorMessage WHERE name = :name")
    protected abstract void setErrorMessage(String name, String errorMessage);

    @Query("UPDATE cloud_items SET download_url = :downloadURL WHERE name = :name")
    protected abstract void setDownloadURL(String name, String downloadURL);


    @Transaction
    @Update
    public void markAsProcessing(String name, String sessionId) {
        setState(name, CloudItem.State.PROCESSING);
        setSessionId(name, sessionId);
    }

    @Transaction
    @Update
    public void markHasError(String name, String errorMessage) {
        setState(name, CloudItem.State.ERROR);
        setErrorMessage(name, errorMessage);
    }

    @Transaction
    @Update
    public void markHasDownloadURL(String name, String downloadURL) {
        setState(name, CloudItem.State.HAS_URL);
        setDownloadURL(name, downloadURL);
    }
}
