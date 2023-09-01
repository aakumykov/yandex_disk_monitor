package com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository;

import android.content.Context;
import android.database.sqlite.SQLiteConstraintException;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;

import com.github.aakumykov.yandex_disk_monitor.App;
import com.github.aakumykov.yandex_disk_monitor.ItemType;
import com.github.aakumykov.yandex_disk_monitor.config.ConcurrencyConfig;
import com.github.aakumykov.yandex_disk_monitor.decorators.DisplayedItem;
import com.github.aakumykov.yandex_disk_monitor.enums.OpState;
import com.github.aakumykov.yandex_disk_monitor.enums.SortingMode;
import com.github.aakumykov.yandex_disk_monitor.enums.SoundFileState;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.model.DownloadLinkInfo;
import com.github.aakumykov.yandex_disk_monitor.model.ImageInfo;
import com.github.aakumykov.yandex_disk_monitor.model.PreviewInfo;
import com.github.aakumykov.yandex_disk_monitor.model.SoundFileInfo;
import com.github.aakumykov.yandex_disk_monitor.repository.room.AppDatabase;
import com.github.aakumykov.yandex_disk_monitor.repository.room.CloudItemProbeBrakesDAO;
import com.github.aakumykov.yandex_disk_monitor.repository.room.CloudItemResettingDAO;
import com.github.aakumykov.yandex_disk_monitor.repository.room.CloudItemsDAO;
import com.github.aakumykov.yandex_disk_monitor.repository.room.SoundFileDAO;
import com.github.aakumykov.yandex_disk_monitor.utils.EnumUtils;

import java.io.File;
import java.util.List;

import io.reactivex.Completable;
import io.reactivex.Single;

public class CloudItemRepository {

    private static final String DEBUG_TAG = "DEBUG_TAG";
    @Nullable private static CloudItemRepository sOurInstance;
    private final CloudItemsDAO mItemsDAO;
    private final CloudItemResettingDAO mItemResettingDAO;
    private final CloudItemProbeBrakesDAO mCloudItemProbeBrakesDAO;
    private final SoundFileDAO mSoundFileDAO;

    public static synchronized CloudItemRepository getInstance(@NonNull Context context) {
        if (null == sOurInstance) {
            debugLog("sOurInstance == null");

            final AppDatabase appDatabase = App.getAppDatabase(context);
            if (null == appDatabase)
                debugLog("AppDatabase == null");
            else
                sOurInstance = new CloudItemRepository(
                        appDatabase.getCloudItemsDAO(),
                        appDatabase.getCloudItemResettingDAO(),
                        appDatabase.getCloudItemProbeBrakesDAO(),
                        appDatabase.getSoundFileDAO()
                );
        }

        return sOurInstance;
    }

    private CloudItemRepository(CloudItemsDAO cloudItemsDAO,
                                CloudItemResettingDAO cloudItemResettingDAO,
                                CloudItemProbeBrakesDAO cloudItemProbeBrakesDAO,
                                SoundFileDAO soundFileDAO) {
        mItemsDAO = cloudItemsDAO;
        mItemResettingDAO = cloudItemResettingDAO;
        mCloudItemProbeBrakesDAO = cloudItemProbeBrakesDAO;
        mSoundFileDAO = soundFileDAO;
    }


    // Один элемент
    public LiveData<CloudItem> getItem(String itemId) {
        return mItemsDAO.getItemAsLiveData(itemId);
    }


    // Список всех элементов
    public LiveData<List<CloudItem>> getAllItems(SortingMode sortingMode) {
        switch (sortingMode) {

            case BY_FILE_CREATION_TIME_FROM_NEW_TO_OLD:
                return mItemsDAO.getAllItemsByTimeFromNewToOld();

            case BY_FILE_CREATION_TIME_FROM_OLD_TO_NEW:
                return mItemsDAO.getAllItemsByTimeFromOldToNew();

            case BY_FILE_NAME_DIRECT:
//                return mItemsDAO.getAllItemsByNameDirect();

            case BY_FILE_NAME_REVERSE:
//                return mItemsDAO.getAllItemsByNameDirect();

            default:
                throw EnumUtils.unknownValueException(sortingMode);
        }
    }


    // Список элементов новее определённого времени
    public LiveData<List<CloudItem>> getNewItemsSimple(long tabTime) {
        return mItemsDAO.getNewItemsSimple(tabTime);
    }

    public LiveData<List<CloudItem>> getNewItems(SortingMode sortingMode, long fromTime) {
        switch (sortingMode) {
            case BY_FILE_CREATION_TIME_FROM_NEW_TO_OLD:
                return mItemsDAO.getNewItemsByTimeDirect(fromTime);
            default:
                return mItemsDAO.getNewItemsByTimeReverse(fromTime);
        }
    }


    public void setPreviewState(String cloudItemName, OpState opState) {
        mItemsDAO.setPreviewState(cloudItemName, opState);
    }

    public void setPreviewState(CloudItem cloudItem, OpState opState) {
        mItemsDAO.setPreviewState(cloudItem.name, opState);
    }

    public void setPreviewFilePath(String cloudItemName, String previewFilePath) {
        mItemsDAO.setPreviewFilePath(cloudItemName, previewFilePath);
    }

    public void setPreviewFilePath(CloudItem cloudItem, String previewFilePath) {
        mItemsDAO.setPreviewFilePath(cloudItem.name, previewFilePath);
    }

    public void markPreviewAsSuccess(@NonNull String cloudItemName, @NonNull String previewFilePath) {
        mItemsDAO.markPreviewAsSuccess(cloudItemName, previewFilePath);
    }

    public void markPreviewAsError(String cloudItemName, String errorMessage) {
        mItemsDAO.markPreviewAsError(cloudItemName, errorMessage);
    }

    public void markPreviewAsError(CloudItem cloudItem, String errorMessage) {
        mItemsDAO.markPreviewAsError(cloudItem.name, errorMessage);
    }

    public void clearPreviewFilePath(CloudItem cloudItem) {
        mItemsDAO.setPreviewFilePath(cloudItem.name, null);
    }


    public void deleteAllItems() {
        mItemsDAO.deleteAllItems();
    }

    public boolean hasItem(String itemName) {
        return mItemsDAO.hasItem(itemName);
    }

    public boolean itemIsChanged(CloudItem freshCloudItem) {

        @Nullable CloudItem existingItem = mItemsDAO.getItem(freshCloudItem.name);

        if (null == existingItem)
            throw new RuntimeException("Запись с именем '"+freshCloudItem.name+"' не найдена в БД.");

        DisplayedItem displayedItem = new DisplayedItem(existingItem);

        // Если запись в БД содержит ошибки, сразу обновляю её.
        if (displayedItem.hasError())
            return true;

        return existingItem.mTime != freshCloudItem.mTime;
    }

    public void update(CloudItem cloudItem) {
        mItemsDAO.update(cloudItem);
    }

    public void addItem(CloudItem cloudItem) throws CloudItemRepositoryDuplicateException {
        // При получении списка из облака каталоги всегда (для Яндекс.Диска)
        // идут первыми, поэтому их нужно пропускать.
        if (cloudItem.isDir)
            mItemsDAO.addItemIgnoringDuplicates(cloudItem);
        else
            try {
                mItemsDAO.addItemFailingOnDuplicates(cloudItem);
            } catch (SQLiteConstraintException e) {
                throw new CloudItemRepositoryDuplicateException(e);
            }
    }


    public void setDownloadLinkState(String cloudItemName, OpState opState) {
        mItemsDAO.setDownloadLinkState(cloudItemName, opState);
    }

    public void setDownloadLinkState(CloudItem cloudItem, OpState opState) {
        mItemsDAO.setDownloadLinkState(cloudItem.name, opState);
    }

    public void setDownloadLink(String cloudItemName, String url) {
        mItemsDAO.setDownloadLink(cloudItemName, url);
    }

    public void setDownloadLink(CloudItem cloudItem, String url) {
        mItemsDAO.setDownloadLink(cloudItem.name, url);
    }

    // TODO: переименовать в mark*
    public void setDownloadLinkError(String cloudItemName, String errorMessage) {
        mItemsDAO.markDownloadLinkAsError(cloudItemName, errorMessage);
    }

    public void setDownloadLinkError(CloudItem cloudItem, String errorMessage) {
        mItemsDAO.markDownloadLinkAsError(cloudItem.name, errorMessage);
    }


    public void markAsImageLoadingBusy(CloudItem cloudItem) {
        mItemsDAO.markAsImageLoadingBusy(cloudItem.name);
    }

    public void markAsImageLoadingBusy(String cloudItemName) {
        mItemsDAO.markAsImageLoadingBusy(cloudItemName);
    }

    public void markAsImageLoadingSuccess(CloudItem cloudItem, File file) {
        markAsImageLoadingSuccess(cloudItem.name, file);
    }

    public void markAsImageLoadingSuccess(String cloudItemName, File file) {
        mItemsDAO.markAsImageLoadingSuccess(cloudItemName, file.getAbsolutePath());
    }

    public void markAsImageLoadingError(CloudItem cloudItem, String errorMessage) {
        mItemsDAO.markAsImageLoadingError(cloudItem.name, errorMessage);
    }

    public void markAsImageLoadingError(String cloudItemName, String errorMessage) {
        mItemsDAO.markAsImageLoadingError(cloudItemName, errorMessage);
    }

    public CloudItem getNewestItem() {
        return mItemsDAO.getNewestItem();
    }

    public void addList(List<CloudItem> list) {
        mItemsDAO.addList(list);
        // TODO: throw RuntimeException("Пробная ошибка");
    }

    public Completable addListCompletable(List<CloudItem> cloudItemList) {
        return mItemsDAO.addListCompletable(cloudItemList);
    }


    public int getExistingItemsCount() {
        return mItemsDAO.getItemsCount();
    }

    public Single<Integer> getExistingItemsCountSingle() {
        return mItemsDAO.getItemsCountSingle();
    }


    private static void debugLog(String text) {
        Log.d(DEBUG_TAG, text);
    }


    public LiveData<List<PreviewInfo>> getPreviewNeedingItems() {
        return mItemsDAO.getItemsWithoutPreviewLiveData(ConcurrencyConfig.PREVIEW_DOWNLOADING_PARALLELISM);
    }

    public LiveData<List<DownloadLinkInfo>> getDownloadLinkNeedingItems() {
        return mItemsDAO.getItemsWithoutDownloadLinkLiveData(ConcurrencyConfig.DOWNLOAD_LINK_DOWNLOADING_PARALLELISM);
    }

    public LiveData<List<ImageInfo>> getImageNeedingItems() {
        return mItemsDAO.getItemsWithoutImageLiveData(ConcurrencyConfig.IMAGE_DOWNLOADING_PARALLELISM);
    }

    public LiveData<List<SoundFileInfo>> getSoundInfoNeedingItem() {
        return mItemsDAO.getItemWithoutSoundInfoLiveData(ConcurrencyConfig.SOUND_INFO_FETCHING_PARALLELISM);
    }

    @Nullable
    public CloudItem getFirstItem(boolean isDirectSorted) {
        return isDirectSorted ?
                mItemsDAO.getFirstItemFromDirectSortedList() :
                mItemsDAO.getFirstItemFromReverseSortedList();
    }

    public void markAsSoundUploadingBusy(String itemId) {
        mItemsDAO.markAsSoundUploadingBUSY(itemId);
    }

    public void markAsSoundUploadingSuccess(String itemId) {
        mItemsDAO.markAsSoundUploadingSuccess(itemId);
    }

    public void markAsSoundUploadingError(String itemId, String errorMessage) {
        mItemsDAO.markAsSoundUploadingError(itemId, errorMessage);
    }


    public void markAsSoundDownloadingBusy(String itemId) {
        mItemsDAO.markAsSoundDownloadingBusy(itemId);
    }

    public void markAsVideoDownloadingIdle(@NonNull String itemId) {
        mItemsDAO.markAsVideoDownloadingIdle(itemId);
    }

    public void markAsVideoDownloadingBusy(@NonNull String itemId) {
        mItemsDAO.markAsVideoDownloadingBusy(itemId);
    }

    public void markAsVideoDownloadingSuccess(@NonNull String itemId) {
        mItemsDAO.markAsVideoDownloadingSuccess(itemId);
    }

    public void markAsVideoDownloadingError(@NonNull String itemId, String errorMsg) {
        mItemsDAO.markAsVideoDownloadingError(itemId, errorMsg);
    }

    public void markHasNoSound(String itemId) {
        mItemsDAO.markHasNoSoundFile(itemId);
    }

    public void markAsSoundDownloadingError(String itemId, String errorMsg) {
        mItemsDAO.markAsSoundDownloadingError(itemId, errorMsg);
    }

    public void markAsSoundDownloadingSuccess(String itemId) {
        mItemsDAO.markAsSoundDownloadingSuccess(itemId);
    }

    public void markAsSoundCheckingNow(String itemId) {
        mItemsDAO.markAsSoundCheckingNow(itemId);
    }

    public void markHasRemoteSound(String itemId) {
        mItemsDAO.markHasRemoteSound(itemId);
    }

    public void markAsSoundCheckingError(String itemId, String errorMessage) {
        mItemsDAO.markAsSoundCheckingError(itemId, errorMessage);
    }

    public LiveData<CloudItem> getItemAsLiveData(String itemId) {
        return mItemsDAO.getItemAsLiveData(itemId);
    }

    public void resetItemState(@NonNull CloudItem cloudItem) {
        mItemsDAO.resetItemState(cloudItem);
    }

    public void setSoundFileState(String id, SoundFileState soundFileState) {
        mItemsDAO.setSoundFileState(id, soundFileState);
    }

    public LiveData<ImageInfo> getImageInfo(String itemId) {
        return mItemsDAO.getImageInfoAsLiveData(itemId);
    }

    public void resetDownloadLinkState(String itemId) {
        mItemResettingDAO.resetDownloadLinkState(itemId);
    }

    public void resetImageState(String itemId) {
        mItemResettingDAO.resetImageState(itemId);
    }

    public LiveData<DownloadLinkInfo> getDownloadLinkLiveData(String itemId) {
        return mItemsDAO.getDownloadLinkInfoAsLiveData(itemId);
    }

    public CloudItem getItemByName(String name) {
        return mItemsDAO.getItem(name);
    }

    public void changeItemType(@NonNull String itemId, @NonNull ItemType itemType) {
        mItemsDAO.changeItemType(itemId, itemType);
    }

    public LiveData<List<CloudItem>> getItemsWithCheckingId(@NonNull String newItemsId) {
        return mItemsDAO.getItemsWithCheckingId(newItemsId);
    }

    @Nullable
    public String getDownloadLink(@NonNull String itemId) {
        return mItemsDAO.getDownloadLink(itemId);
    }

    public CloudItem getItemById(@NonNull String itemId) {
        return mItemsDAO.getItemById(itemId);
    }


    // Мметоды для испытаний
    public void probeBreakImage(CloudItem cloudItem) {
        mCloudItemProbeBrakesDAO.probeBreakImage(cloudItem.id);
    }

    public void probeBreakPreview(CloudItem cloudItem) {
        mCloudItemProbeBrakesDAO.probeBreakPreview(cloudItem.id);
    }

    public void probeBreakDownloadLink(CloudItem cloudItem) {
        mCloudItemProbeBrakesDAO.probeBreakDownloadLink(cloudItem.id);
    }

    public void setVideoDownloadingWorkId(@NonNull String itemId, @Nullable String workId) {
        mItemsDAO.setVideoDownloadingWorkId(itemId, workId);
    }

    @Nullable
    public String getVideoDownloadingWorkId(@NonNull String itemId) {
        return mItemsDAO.getVideoDownloadingWorkId(itemId);
    }

    public LiveData<SoundFileState> getSoundFileState(String itemId) {
        return mSoundFileDAO.getSoundFileState(itemId);
    }
}
