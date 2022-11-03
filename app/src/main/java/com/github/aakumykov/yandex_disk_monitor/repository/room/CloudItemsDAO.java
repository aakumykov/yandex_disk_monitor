package com.github.aakumykov.yandex_disk_monitor.repository.room;

import static androidx.room.OnConflictStrategy.REPLACE;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;

import com.github.aakumykov.yandex_disk_monitor.enums.OpState;
import com.github.aakumykov.yandex_disk_monitor.enums.SortingMode;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItemDownloadLinkInfo;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItemImageInfo;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItemPreviewInfo;
import com.github.aakumykov.yandex_disk_monitor.utils.DbUtils;

import java.util.List;

import io.reactivex.Completable;
import io.reactivex.Single;

@Dao
public abstract class CloudItemsDAO {

    // Старые примитивные методы
    @Deprecated
    @Query("SELECT * FROM cloud_items WHERE fetch_time > :fromTime")
    public abstract LiveData<List<CloudItem>> getNewItemsSimple(long fromTime);


    // ----- Все элементы -----
    // Отсортированные по имени
    @Query("SELECT * FROM cloud_items ORDER BY name ASC")
    public abstract LiveData<List<CloudItem>> getAllItemsByNameDirect();

    @Query("SELECT * FROM cloud_items ORDER BY name DESC")
    public abstract LiveData<List<CloudItem>> getAllItemsByNameReverse();

    // Отсортированные по времени (создания)
    @Query("SELECT * FROM cloud_items ORDER BY c_time ASC")
    public abstract LiveData<List<CloudItem>> getAllItemsByTimeDirect();

    @Query("SELECT * FROM cloud_items ORDER BY c_time DESC")
    public abstract LiveData<List<CloudItem>> getAllItemsByTimeReverse();


    // ----- Новые элементы -----
    // Отсортированные по имени
    @Query("SELECT * FROM cloud_items WHERE fetch_time > :fromTime ORDER BY name ASC")
    public abstract LiveData<List<CloudItem>> getNewItemsByNameDirect(long fromTime);

    @Query("SELECT * FROM cloud_items WHERE fetch_time > :fromTime ORDER BY name DESC")
    public abstract LiveData<List<CloudItem>> getNewItemsByNameReverse(long fromTime);

    // Отсортированные по времени (создания)
    @Query("SELECT * FROM cloud_items WHERE fetch_time > :fromTime ORDER BY c_time ASC")
    public abstract LiveData<List<CloudItem>> getNewItemsByTimeDirect(long fromTime);

    @Query("SELECT * FROM cloud_items WHERE fetch_time > :fromTime ORDER BY c_time DESC")
    public abstract LiveData<List<CloudItem>> getNewItemsByTimeReverse(long fromTime);


    @Query("SELECT EXISTS(SELECT 1 FROM cloud_items WHERE name = :name)")
    public abstract boolean hasItem(String name);

    @Query("SELECT * FROM cloud_items WHERE name = :name")
    public abstract CloudItem getItem(String name);

    // TODO: RxJava
    // TODO: убрать "allowMainThreadQueries"

    // FIXME: сделать Rx и обрабатывать ошибки.
    @Insert(onConflict = REPLACE)
    public abstract void addItem(CloudItem cloudItem);

    @Transaction @Insert(onConflict = REPLACE)
    public abstract void addList(List<CloudItem> list);

    @Transaction @Insert(onConflict = REPLACE)
    public abstract Completable addListCompletable(List<CloudItem> cloudItemList);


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
        setPreviewFilePath(cloudItemName, null);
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
        setDownloadLink(cloudItemName, null);
    }

    @Query("UPDATE cloud_items SET download_link_error = :errorMessage WHERE name = :cloudItemName")
    protected abstract void setDownloadLinkError(String cloudItemName, String errorMessage);


    @Transaction @Update
    public void markAsImageLoadingBusy(String cloudItemName) {
        setImageState(cloudItemName, OpState.BUSY);
    }

    @Query("UPDATE cloud_items SET image_state = :opState WHERE name = :cloudItemName")
    protected abstract void setImageState(String cloudItemName, OpState opState);

    @Transaction @Update
    public void markAsImageLoadingSuccess(String cloudItemName, String imageFilePath) {
        setImageState(cloudItemName, OpState.SUCCESS);
        setImageFilePath(cloudItemName, imageFilePath);
    }

    @Query("UPDATE cloud_items SET image_file_path = :imageFilePath WHERE name = :cloudItemName")
    protected abstract void setImageFilePath(String cloudItemName, String imageFilePath);

    @Transaction @Update
    public void markAsImageLoadingError(String cloudItemName, String errorMessage) {
        setImageState(cloudItemName, OpState.ERROR);
        setImageError(cloudItemName, errorMessage);
        setImageFilePath(cloudItemName, null);
    }

    @Query("UPDATE cloud_items SET image_error = :errorMessage WHERE name = :cloudItemName")
    protected abstract void setImageError(String cloudItemName, String errorMessage);


    @Deprecated
    @Query("SELECT * FROM cloud_items ORDER BY c_time DESC LIMIT 1")
    public abstract CloudItem getNewestItem();

    @Query("SELECT count(*) FROM cloud_items")
    public abstract int getItemsCount();

    @Query("SELECT count(*) FROM cloud_items")
    public abstract Single<Integer> getItemsCountSingle();


    @Query("SELECT * FROM cloud_items WHERE download_link != 'null' AND image_state IN ('IDLE','ERROR') LIMIT :limit")
    public abstract LiveData<List<CloudItemImageInfo>> getItemsWithoutImageLiveData(int limit);

//    @Query("SELECT * FROM cloud_items WHERE download_link == 'null' AND download_link_state IN ('IDLE','ERROR') LIMIT :limit")
    @Query("SELECT * FROM cloud_items WHERE download_link_state IN ('IDLE','ERROR') LIMIT :limit")
    public abstract LiveData<List<CloudItemDownloadLinkInfo>> getItemsWithoutDownloadLinkLiveData(int limit);

    @Query("SELECT * FROM cloud_items WHERE preview_state IN ('IDLE','ERROR') LIMIT :limit")
    public abstract LiveData<List<CloudItemPreviewInfo>> getItemsWithoutPreviewLiveData(int limit);


    public CloudItem getBorderItem(SortingMode sortingMode) {
        final String sortingField = DbUtils.sortingMode2fieldName(sortingMode);
        return sortingMode.isDirect() ?
                getBorderItemWithDirectSort(sortingField) :
                getBorderItemWithReverseSort(sortingField);
    }

    @Query("SELECT * FROM cloud_items ORDER BY :sortingField ASC limit 1")
    protected abstract CloudItem getBorderItemWithDirectSort(String sortingField);

    @Query("SELECT * FROM cloud_items ORDER BY :sortingField DESC limit 1")
    protected abstract CloudItem getBorderItemWithReverseSort(String sortingField);
}
