package com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository;

import androidx.lifecycle.LiveData;

import com.github.aakumykov.yandex_disk_monitor.config.LimitsConfig;
import com.github.aakumykov.yandex_disk_monitor.enums.SortingMode;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.repository.room.AllItemsDAO;
import com.github.aakumykov.yandex_disk_monitor.utils.EnumUtils;

import java.util.List;

import io.reactivex.Single;

public class ListingRepository {

    protected static ListingRepository sOurInstance;
    private final AllItemsDAO mAllItemsDAO;


    public static ListingRepository getInstance(AllItemsDAO allItemsDAO) {
        if (null == sOurInstance)
            sOurInstance = new ListingRepository(allItemsDAO);
        return sOurInstance;
    }


    private ListingRepository(AllItemsDAO allItemsDAO) {
        mAllItemsDAO = allItemsDAO;
    }


    public LiveData<List<CloudItem>> getAllItemsFromNewToOld(int pageSize) {
        return mAllItemsDAO.getAllItemsFromNewToOld(pageSize);
    }

    public LiveData<List<CloudItem>> getAllItemsFromOldToNew(int pageSize) {
        return mAllItemsDAO.getAllItemsFromOldToNew(pageSize);
    }

    public Single<List<CloudItem>> loadMoreAllItems(SortingMode sortingMode, CloudItem firstItem, CloudItem lastItem) {

        switch (sortingMode) {
            case TIME_REVERSE:
                return getOlderItemsFromLocalRepo(lastItem);

            case TIME_DIRECT:
                return requestNewerItemsFromServer(firstItem);

            default:
                throw EnumUtils.unknownValueException(sortingMode);
        }
    }

    private Single<List<CloudItem>> requestNewerItemsFromServer(CloudItem firstItem) {
        return Single.error(new RuntimeException("Не реализовано"));
    }

    private Single<List<CloudItem>> getOlderItemsFromLocalRepo(CloudItem lastItem) {
        return mAllItemsDAO.getItemsOlderThan(lastItem.cTime, LimitsConfig.LISTING_LIMIT);
    }

    public Single<List<CloudItem>> loadMoreInReverseSorting(CloudItem lastItemInList, int listingLimit) {
        return mAllItemsDAO.getItemsOlderThan(lastItemInList.cTime, listingLimit);
    }

    public Single<List<CloudItem>> loadMoreInDirectSorting(CloudItem lastItemInList, int listingLimit) {
        return Single.error(new RuntimeException("Не реализовано"));
    }
}
