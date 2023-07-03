package com.github.aakumykov.yandex_disk_monitor.view_models;

import android.util.Log;

import com.github.aakumykov.yandex_disk_client.CloudClient;
import com.github.aakumykov.yandex_disk_monitor.app_preferences.AppPreferences;
import com.github.aakumykov.yandex_disk_monitor.config.LimitsConfig;
import com.github.aakumykov.yandex_disk_monitor.config.ListSortingConfig;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepositoryDuplicateException;
import com.github.aakumykov.yandex_disk_monitor.yandex_disk_client.YandexDiskClient;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;

import dagger.assisted.Assisted;
import dagger.assisted.AssistedInject;
import io.reactivex.Single;

// TODO: экзампляр этого класса должна создавать фабрика из-за вариативности облачного клиента.
public class NewItemsCloudFetcher {

    private static final String TAG = NewItemsCloudFetcher.class.getSimpleName();
    private final AppPreferences mAppPreferences;
    private final YandexDiskClient mYandexDiskClient;
    private final CloudItemRepository mCloudItemRepository;
    private final String mUpdateCheckingId;

    @AssistedInject
    public NewItemsCloudFetcher(AppPreferences appPreferences,
                                YandexDiskClient yandexDiskClient,
                                CloudItemRepository cloudItemRepository,
                                @Assisted String updateCheckingId) {
        mAppPreferences = appPreferences;
        mYandexDiskClient = yandexDiskClient;
        mCloudItemRepository = cloudItemRepository;
        mUpdateCheckingId = updateCheckingId;
    }


    /**
     * Получает из облака новые элементы, начиная с начала списка (отсортированного по времени,
     * от новых к старым) до того момента, как начнутся элементы, уже загруженные программой.
     */
    public Single<Integer> fetchNewItemsAsync() {
        return Single.fromCallable(new Callable<Integer>() {
            @Override
            public Integer call() throws Exception {
                return fetchNewItems();
            }
        });
    }

    public Integer fetchNewItems() throws IOException, CloudClient.CloudClientException {
        return loadFromOffsetUntilFirstExistingItem(0, new ArrayList<>());
    }


    /**
     * Возвращает число загруженных элементов.
     */
    private Integer loadFromOffsetUntilFirstExistingItem(
            final int offset,
            final List<CloudItem> alreadyLoadedList
    )
            throws IOException, CloudClient.CloudClientException
    {
        final String resourceKey = mAppPreferences.getResourceKey();
        if (null == resourceKey)
            throw new IllegalStateException("Cloud resource key is null");

        final List<CloudItem> list = mYandexDiskClient.getList(resourceKey,
                null,
                ListSortingConfig.DEFAULT_SORTING_MODE,
                offset,
                LimitsConfig.CHECK_FOR_UPDATES_LOADING_PORTION_SIZE);

        return saveAndLoadMore(list, alreadyLoadedList);
    }


    private Integer saveAndLoadMore(
            List<CloudItem> justLoadedList,
            final List<CloudItem> existingItemsList
    )
            throws CloudClient.CloudClientException, IOException
    {
        try {
            int successfullySavedItemsCount = 0;

            for (CloudItem cloudItem : justLoadedList) {

                cloudItem.setUpdateCheckId(mUpdateCheckingId.toString());

                mCloudItemRepository.addItem(cloudItem);

                existingItemsList.add(cloudItem);
                successfullySavedItemsCount += 1;
            }

            return loadFromOffsetUntilFirstExistingItem(successfullySavedItemsCount, existingItemsList);
        }
        catch (CloudItemRepositoryDuplicateException e) {
            Log.d(TAG, "saveAndLoadMore: дошли до начала существующего списка, " +
                    "получение новых элементов завершено.");
            return existingItemsList.size();
        }
    }
}
