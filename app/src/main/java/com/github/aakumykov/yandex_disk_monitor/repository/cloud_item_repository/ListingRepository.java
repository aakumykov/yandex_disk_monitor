package com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository;

import androidx.lifecycle.LiveData;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.repository.room.AllItemsDAO;

import java.util.List;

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
}
