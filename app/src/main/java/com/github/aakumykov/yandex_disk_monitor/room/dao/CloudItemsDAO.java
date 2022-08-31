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

    @Query("UPDATE cloud_items SET local_file_path = :localFilePath WHERE name = :name")
    protected abstract void setFilePath(String name, String localFilePath);

    @Query("UPDATE cloud_items SET preview_file_path = :previewFilePath WHERE name = :name")
    protected abstract void setPreviewFilePath(String name, String previewFilePath);



    @Transaction @Update
    public void markAsProcessing(CloudItem cloudItem, String sessionId) {
        setState(cloudItem.name, CloudItem.State.PROCESSING);
        setSessionId(cloudItem.name, sessionId);
    }

    @Transaction @Update
    public void markHasError(CloudItem cloudItem, String errorMessage) {
        setState(cloudItem.name, CloudItem.State.ERROR);
        setErrorMessage(cloudItem.name, errorMessage);
    }

    @Transaction @Update
    public void markHasDownloadURL(CloudItem cloudItem, String downloadURL) {
        setState(cloudItem.name, CloudItem.State.HAS_URL);
        setDownloadURL(cloudItem.name, downloadURL);
    }

    @Transaction @Update
    public void markHasPreview(CloudItem cloudItem, String previewFilePath) {
        setState(cloudItem.name, CloudItem.State.HAS_PREVIEW);
        setPreviewFilePath(cloudItem.name, previewFilePath);
    }

    @Transaction @Update
    public void markHasLocalFile(CloudItem cloudItem, String localFilePath) {
        setState(cloudItem.name, CloudItem.State.HAS_LOCAL_IMAGE);
        setFilePath(cloudItem.name, localFilePath);
    }
}
