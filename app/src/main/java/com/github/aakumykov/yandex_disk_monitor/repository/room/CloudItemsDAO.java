package com.github.aakumykov.yandex_disk_monitor.repository.room;

import static androidx.room.OnConflictStrategy.ABORT;
import static androidx.room.OnConflictStrategy.REPLACE;

import android.database.sqlite.SQLiteConstraintException;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;

import com.github.aakumykov.yandex_disk_monitor.ItemType;
import com.github.aakumykov.yandex_disk_monitor.config.ErrorCountConfig;
import com.github.aakumykov.yandex_disk_monitor.enums.OpState;
import com.github.aakumykov.yandex_disk_monitor.enums.SoundFileState;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.model.DownloadLinkInfo;
import com.github.aakumykov.yandex_disk_monitor.model.ImageInfo;
import com.github.aakumykov.yandex_disk_monitor.model.PreviewInfo;
import com.github.aakumykov.yandex_disk_monitor.model.SoundFileInfo;

import java.util.List;

import io.reactivex.Completable;
import io.reactivex.Single;

@Dao
public abstract class CloudItemsDAO {

    private static final String IMAGE_INFO_FIELDS = "name, id, download_link, " +
            "file_name, image_state, image_file_path, image_error, image_error_count";

    private static final String DOWNLOAD_LINK_INFO_FIELDS = "name, id, " +
            "download_link, download_link_state, download_link_error, download_link_error_count, " +
            "resource_key, resource_path";

    // Старые примитивные методы
    @Deprecated
    @Query("SELECT * FROM cloud_items WHERE fetch_time > :fromTime")
    public abstract LiveData<List<CloudItem>> getNewItemsSimple(long fromTime);


    // ----- Все элементы -----
    @Query("SELECT * FROM cloud_items WHERE is_dir = 0 ORDER BY c_time ASC")
    public abstract LiveData<List<CloudItem>> getAllItemsByTimeFromOldToNew();

    @Query("SELECT * FROM cloud_items WHERE is_dir = 0 ORDER BY c_time DESC")
    public abstract LiveData<List<CloudItem>> getAllItemsByTimeFromNewToOld();


    // ----- Новые элементы -----
    @Query("SELECT * FROM cloud_items WHERE fetch_time > :fromTime ORDER BY c_time ASC")
    public abstract LiveData<List<CloudItem>> getNewItemsByTimeDirect(long fromTime);

    @Query("SELECT * FROM cloud_items WHERE fetch_time > :fromTime ORDER BY c_time DESC")
    public abstract LiveData<List<CloudItem>> getNewItemsByTimeReverse(long fromTime);

    @Query("SELECT * FROM cloud_items WHERE update_check_id = :newItemsId")
    public abstract LiveData<List<CloudItem>> getItemsWithCheckingId(String newItemsId);


    @Query("SELECT EXISTS(SELECT 1 FROM cloud_items WHERE name = :name)")
    public abstract boolean hasItem(String name);

    @Query("SELECT * FROM cloud_items WHERE name = :name")
    public abstract CloudItem getItem(String name);

    @Query("SELECT * FROM cloud_items WHERE id = :itemId")
    public abstract CloudItem getItemById(String itemId);

    // TODO: RxJava
    // TODO: убрать "allowMainThreadQueries"

    // FIXME: сделать Rx и обрабатывать ошибки.


    @Insert(onConflict = ABORT)
    public abstract void addItemFailingOnDuplicates(CloudItem cloudItem) throws SQLiteConstraintException;

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    public abstract void addItemIgnoringDuplicates(CloudItem cloudItem);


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


    @Transaction
    public void markPreviewAsSuccess(String cloudItemName, String previewFilePath) {
        setPreviewState(cloudItemName, OpState.SUCCESS);
        clearPreviewError(cloudItemName);
        setPreviewFilePath(cloudItemName, previewFilePath);
    }

    @Transaction
    public void markPreviewAsError(String cloudItemName, String errorMessage) {
        setPreviewState(cloudItemName, OpState.ERROR);
        setPreviewError(cloudItemName, errorMessage);
        setPreviewFilePath(cloudItemName, null);
    }

    @Query("UPDATE cloud_items SET preview_state = :opState WHERE name = :cloudItemName")
    public abstract void setPreviewState(String cloudItemName, OpState opState);

    @Query("UPDATE cloud_items SET preview_file_path = :path WHERE name = :cloudItemName")
    public abstract void setPreviewFilePath(String cloudItemName, String path);

    @Query("UPDATE cloud_items SET preview_error = :errorMessage, preview_error_count = preview_error_count + 1 WHERE name = :cloudItemName")
    protected abstract void setPreviewError(String cloudItemName, String errorMessage);


    @Query("UPDATE cloud_items SET download_link_state = :opState WHERE name = :cloudItemName")
    public abstract void setDownloadLinkState(String cloudItemName, OpState opState);

    @Query("UPDATE cloud_items SET download_link = :url WHERE name = :cloudItemName")
    public abstract void setDownloadLink(String cloudItemName, String url);

    @Transaction
    public void markDownloadLinkAsError(String cloudItemName, String errorMessage) {
        setDownloadLinkError(cloudItemName, OpState.ERROR, errorMessage);
    }

    @Query("UPDATE cloud_items SET " +
            "download_link = null, " +
            "download_link_state = :opState, " +
            "download_link_error = :errorMessage, " +
            "download_link_error_count = download_link_error_count + 1 " +
            "WHERE name = :cloudItemName")
    protected abstract void setDownloadLinkError(String cloudItemName, OpState opState, String errorMessage);


    @Transaction
    public void markAsImageLoadingBusy(String cloudItemName) {
        setImageState(cloudItemName, OpState.BUSY);
    }

    @Query("UPDATE cloud_items SET image_state = :opState WHERE name = :cloudItemName")
    protected abstract void setImageState(String cloudItemName, OpState opState);

    @Transaction
    public void markAsImageLoadingSuccess(String cloudItemName, String imageFilePath) {
        setImageState(cloudItemName, OpState.SUCCESS);
        setImageFilePath(cloudItemName, imageFilePath);
    }

    @Query("UPDATE cloud_items SET image_file_path = :imageFilePath WHERE name = :cloudItemName")
    protected abstract void setImageFilePath(String cloudItemName, String imageFilePath);

    public void markAsImageLoadingError(String cloudItemName, String errorMessage) {
        setImageError(cloudItemName, OpState.ERROR, errorMessage);
    }

    @Query("UPDATE cloud_items SET " +
            "image_state = :opState, " +
            "image_error = :errorMessage, " +
            "image_error_count = image_error_count + 1, " +
            "image_file_path = null " +
            "WHERE name = :cloudItemName")
    protected abstract void setImageError(String cloudItemName,
                                          OpState opState,
                                          String errorMessage);


    @Deprecated
    @Query("SELECT * FROM cloud_items ORDER BY c_time DESC LIMIT 1")
    public abstract CloudItem getNewestItem();

    @Query("SELECT count(*) FROM cloud_items")
    public abstract int getItemsCount();

    @Query("SELECT count(*) FROM cloud_items")
    public abstract Single<Integer> getItemsCountSingle();


    @Query("SELECT "+IMAGE_INFO_FIELDS +
            " FROM cloud_items " +
            "WHERE is_dir = 0 " +
            "AND download_link != 'null' " +
            "AND image_state IN ('IDLE','ERROR') " +
            "AND image_error_count < " + ErrorCountConfig.IMAGE_ERROR_LIMIT +
            " LIMIT :limit")
    public abstract LiveData<List<ImageInfo>> getItemsWithoutImageLiveData(int limit);

    @Query("SELECT " + DOWNLOAD_LINK_INFO_FIELDS +
            " FROM cloud_items " +
            "WHERE is_dir = 0 " +
            "AND download_link_state IN ('IDLE','ERROR') " +
            "AND download_link_error_count < " + ErrorCountConfig.DOWNLOAD_LINK_ERROR_LIMIT +
            " LIMIT :limit")
    public abstract LiveData<List<DownloadLinkInfo>> getItemsWithoutDownloadLinkLiveData(int limit);

    @Query("SELECT name, id, preview_state, preview_url, preview_file_path, preview_error " +
            "FROM cloud_items " +
            "WHERE is_dir = 0 " +
            "AND preview_state IN ('IDLE','ERROR') " +
            "AND preview_error_count < " + ErrorCountConfig.PREVIEW_ERROR_LIMIT +
            " LIMIT :limit")
    public abstract LiveData<List<PreviewInfo>> getItemsWithoutPreviewLiveData(int limit);

    @Query("SELECT name, id, sound_file_state " +
            "FROM cloud_items " +
            "WHERE is_dir = 0 " +
            "AND sound_file_state IN ('UNKNOWN', 'ERROR') " +
            "AND sound_file_error_count < " + ErrorCountConfig.SOUND_ERROR_LIMIT +
            " LIMIT :limit")
    public abstract LiveData<List<SoundFileInfo>> getItemWithoutSoundInfoLiveData(int limit);


    @Query("SELECT * FROM cloud_items ORDER BY c_time DESC LIMIT 1")
    public abstract CloudItem getFirstItemFromDirectSortedList();

    @Query("SELECT * FROM cloud_items ORDER BY c_time ASC LIMIT 1")
    public abstract CloudItem getFirstItemFromReverseSortedList();


    // Звук

    // TODO: убрать стирание ошибки в методах
    @Transaction
    public void markAsSoundCheckingNow(String itemId) {
        setSoundFileState(itemId, SoundFileState.CHECKING_NOW);
        setSoundError(itemId, null);
    }

    @Transaction
    public void markAsSoundCheckingError(String itemId, String errorMessage) {
        setSoundFileState(itemId, SoundFileState.CHECKING_ERROR);
        setSoundError(itemId, errorMessage);
    }

    public void markHasRemoteSound(String itemId) {
        setSoundFileState(itemId, SoundFileState.EXISTS_REMOTELY);
    }

    @Transaction
    public void markAsSoundUploadingBUSY(String itemId) {
        setSoundFileState(itemId, SoundFileState.UPLOADING_NOW);
        clearSoundError(itemId);
    }

    // FIXME: спорная логика
    @Transaction
    public void markAsSoundUploadingSuccess(String itemId) {
        setSoundFileState(itemId, SoundFileState.EXISTS_BOTH);
        clearSoundError(itemId);
    }

    @Transaction
    public void markAsSoundUploadingError(String itemId, String errorMsg) {
        setSoundFileState(itemId, SoundFileState.UPLOADING_ERROR);
        setSoundError(itemId, errorMsg);
    }

    @Transaction
    public void markAsSoundDownloadingBusy(String itemId) {
        setSoundFileState(itemId, SoundFileState.DOWNLOADING_NOW);
        clearSoundError(itemId);
    }

    @Transaction
    public void markAsVideoDownloadingIdle(String itemId) {
        setVideoFileState(itemId, OpState.IDLE);
        clearVideoError(itemId);
    }

    @Transaction
    public void markAsVideoDownloadingBusy(String itemId) {
        setVideoFileState(itemId, OpState.BUSY);
        clearVideoError(itemId);
    }

    @Transaction
    public void markAsVideoDownloadingSuccess(String itemId) {
        setVideoFileState(itemId, OpState.SUCCESS);
        clearVideoError(itemId);
    }

    @Transaction
    public void markAsVideoDownloadingError(String itemId, String errorMsg) {
        setVideoFileState(itemId, OpState.ERROR);
        setVideoError(itemId, errorMsg);
    }

    @Transaction
    public void markHasNoSoundFile(String itemId) {
        setSoundFileState(itemId, SoundFileState.NOT_EXISTS_REMOTELY);
        clearSoundError(itemId);
    }

    @Transaction
    public void markAsSoundDownloadingSuccess(String itemId) {
        setSoundFileState(itemId, SoundFileState.EXISTS_BOTH);
        clearSoundError(itemId);
    }

    @Transaction
    public void markAsSoundDownloadingError(String itemId, String errorMsg) {
        setSoundFileState(itemId, SoundFileState.DOWNLOADING_ERROR);
        setSoundError(itemId, errorMsg);
    }



    @Query("UPDATE cloud_items SET sound_file_state = :soundFileState WHERE id = :itemId")
    public abstract void setSoundFileState(String itemId, SoundFileState soundFileState);

    @Query("UPDATE cloud_items SET " +
            "sound_file_error = :errorMsg, " +
            "sound_file_error_count = sound_file_error_count + 1 " +
            "WHERE id = :itemId")
    protected abstract void setSoundError(String itemId, String errorMsg);

    @Query("UPDATE cloud_items SET video_file_error = :errorMsg WHERE id = :itemId")
    protected abstract void setVideoError(String itemId, String errorMsg);

    @Query("UPDATE cloud_items SET sound_file_error = null, sound_file_error_count = 0 WHERE id = :itemId")
    protected abstract void clearSoundError(String itemId);

    @Query("UPDATE cloud_items SET video_file_state = :opState WHERE id = :itemId")
    public abstract void setVideoFileState(String itemId, OpState opState);

    @Query("UPDATE cloud_items SET video_file_error = null WHERE id = :itemId")
    protected abstract void clearVideoError(String itemId);

    @Query("UPDATE cloud_items SET preview_error = null, preview_error_count = 0 WHERE name = :itemName")
    protected abstract void clearPreviewError(String itemName);

    @Query("UPDATE cloud_items SET image_error = null, image_error_count = 0 WHERE name = :itemName")
    protected abstract void clearImageError(String itemName);

    @Query("UPDATE cloud_items SET download_link_error = null, download_link_error_count = 0 WHERE name = :itemName")
    protected abstract void clearDownloadLinkError(String itemName);


    @Query("SELECT * FROM cloud_items WHERE id = :itemId")
    public abstract LiveData<CloudItem> getItemAsLiveData(String itemId);

    @Transaction
    public void resetItemState(CloudItem cloudItem) {

        final String itemName = cloudItem.name;
        final String itemId = cloudItem.id;

        setDownloadLink(itemName, null);
        setDownloadLinkState(itemName, OpState.IDLE);
        clearDownloadLinkError(itemName);

        setImageState(itemName, OpState.IDLE);
        setImageFilePath(itemName, null);
        clearImageError(itemName);

        setVideoFileState(itemId, OpState.IDLE);
        setVideoError(itemId, "");

        // Preview сбрасывать не нужно.

//        setSoundFileState(itemId, SoundFileState.UNKNOWN);
//        clearSoundError(itemId);
    }

    @Query("SELECT "+IMAGE_INFO_FIELDS+" FROM cloud_items WHERE id = :itemId")
    public abstract LiveData<ImageInfo> getImageInfoAsLiveData(String itemId);

    @Query("SELECT "+DOWNLOAD_LINK_INFO_FIELDS+" FROM cloud_items WHERE id = :itemId")
    public abstract LiveData<DownloadLinkInfo> getDownloadLinkInfoAsLiveData(String itemId);

    @Query("UPDATE cloud_items SET item_type = :itemType WHERE id = :itemId")
    public abstract void changeItemType(String itemId, ItemType itemType);


    @Query("SELECT download_link FROM cloud_items WHERE id = :itemId")
    public abstract String getDownloadLink(String itemId);



    @Query("UPDATE cloud_items SET video_downloading_work_id = :workId WHERE id = :itemId")
    public abstract void setVideoDownloadingWorkId(String itemId, String workId);

    @Query("SELECT video_downloading_work_id FROM cloud_items WHERE id = :itemId")
    public abstract String getVideoDownloadingWorkId(String itemId);
}
