package com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.repository.room.AllItemsDAO;
import com.github.aakumykov.yandex_disk_monitor.tools.UpdatesFetcher;

import java.util.List;

import io.reactivex.Single;

public class ListingRepository {

    protected static ListingRepository sOurInstance;
    private final AllItemsDAO mAllItemsDAO;
    private final UpdatesFetcher mUpdatesFetcher;


    public static ListingRepository getInstance(AllItemsDAO allItemsDAO, UpdatesFetcher updatesFetcher) {
        if (null == sOurInstance)
            sOurInstance = new ListingRepository(allItemsDAO, updatesFetcher);
        return sOurInstance;
    }


    private ListingRepository(AllItemsDAO allItemsDAO, UpdatesFetcher updatesFetcher) {
        mAllItemsDAO = allItemsDAO;
        mUpdatesFetcher = updatesFetcher;
    }



    public LiveData<List<CloudItem>> getAllItemsFromNewToOld(int pageSize) {
        return mAllItemsDAO.getAllItemsFromNewToOld(pageSize);
    }

    public LiveData<List<CloudItem>> getAllItemsFromOldToNew(int pageSize) {
        return mAllItemsDAO.getAllItemsFromOldToNew(pageSize);
    }



    public Single<List<CloudItem>> loadMoreInReverseSorting(@NonNull CloudItem lastItemInList, int listingLimit) {
        return mAllItemsDAO.getItemsOlderThan(lastItemInList.cTime, listingLimit);
    }

    // FIXME: не реализовано
    public Single<List<CloudItem>> loadMoreInDirectSorting(@NonNull CloudItem lastItemInList, int listingLimit) {
        return Single.error(new RuntimeException("Не реализовано"));
    }



    public Single<List<CloudItem>> checkForNewItemsWithSortingFromNewToOld() {
        final int offset = mAllItemsDAO.getItemsCount();
        return mUpdatesFetcher.fetchAllItemsAfterOffset(offset);
    }

    // FIXME: не реализовано
    public Single<List<CloudItem>> checkForNewItemsWithSortingFromOldToNew() {
        return Single.error(new RuntimeException("не реализовано"));
    }
}
