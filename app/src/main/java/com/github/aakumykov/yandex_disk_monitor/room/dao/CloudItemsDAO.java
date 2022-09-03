package com.github.aakumykov.yandex_disk_monitor.room.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.model.OpState;

import java.util.List;

@Dao
public abstract class CloudItemsDAO {

    @Query("SELECT * FROM cloud_items")
    public abstract LiveData<List<CloudItem>> getAllItems();

    @Query("SELECT EXISTS(SELECT 1 FROM cloud_items WHERE name = :name)")
    public abstract boolean hasItem(String name);

    // TODO: RxJava
    // TODO: allowMainThreadQueries

    // FIXME: сделать Rx и обрабатывать ошибки.
    @Insert
    public abstract void addItem(CloudItem cloudItem);

    @Update
    public abstract void update(CloudItem cloudItem);

    public boolean itemIsChanged(CloudItem cloudItem) {
        return ! hasItemWithIdAndMTime(cloudItem.name, cloudItem.mTime);
    }

    @Query("SELECT EXISTS(SELECT * FROM cloud_items WHERE name = :name AND m_time = :mTime)")
    protected abstract boolean hasItemWithIdAndMTime(String name, long mTime);

    @Query("DELETE FROM cloud_items")
    public abstract void deleteAllItems();


    @Query("UPDATE cloud_items SET preview_state = :opState WHERE name = :cloudItemName")
    public abstract void setPreviewState(String cloudItemName, OpState opState);

    @Query("UPDATE cloud_items SET preview_file_path = :path WHERE name = :cloudItemName")
    public abstract void setPreviewFilePath(String cloudItemName, String path);

    @Transaction @Update
    public void markPreviewAsError(String cloudItemName, String errorMessage) {
        setPreviewState(cloudItemName, OpState.ERROR);
        setPreviewError(cloudItemName, errorMessage);
    }

    @Query("UPDATE cloud_items SET preview_error = :errorMessage WHERE name = :cloudItemName")
    protected abstract void setPreviewError(String cloudItemName, String errorMessage);


    @Query("UPDATE cloud_items SET download_link_state = :opState WHERE name = :cloudItemName")
    public abstract void setDownloadLinkState(String cloudItemName, OpState opState);

    @Query("UPDATE cloud_items SET download_link = :url WHERE name = :cloudItemName")
    public abstract void setDownloadLink(String cloudItemName, String url);

    @Transaction @Update
    public void markDownloadLinkAsError(String cloudItemName, String errorMessage) {
        setDownloadLinkState(cloudItemName, OpState.ERROR);
        setDownloadLinkError(cloudItemName, errorMessage);
    }

    @Query("UPDATE cloud_items SET download_link_error = :errorMessage WHERE name = :cloudItemName")
    protected abstract void setDownloadLinkError(String cloudItemName, String errorMessage);
}
