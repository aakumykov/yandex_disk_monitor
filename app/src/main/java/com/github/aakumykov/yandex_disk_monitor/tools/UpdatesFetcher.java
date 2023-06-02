package com.github.aakumykov.yandex_disk_monitor.tools;

import android.text.TextUtils;

import com.github.aakumykov.yandex_disk_monitor.app_preferences.AppPreferences;
import com.github.aakumykov.yandex_disk_monitor.cloud_adapters.yandex_disk.YandexDiskCloudAdapter;
import com.github.aakumykov.yandex_disk_monitor.cloud_adapters.yandex_disk.YandexDiskRequestParams;
import com.github.aakumykov.yandex_disk_monitor.config.LimitsConfig;
import com.github.aakumykov.yandex_disk_monitor.fetch_result.ListFetchResult;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;

import java.util.List;
import java.util.stream.Collectors;

import io.reactivex.Completable;
import io.reactivex.Single;
import io.reactivex.SingleSource;
import io.reactivex.functions.Function;

/**
 * Соединяет облачный адаптер с хранилищем:
 * берёт из одного, сохраняет в другом.
 */
public class UpdatesFetcher {

    private final AppPreferences mAppPreferences;
    private final CloudItemRepository mCloudItemRepository;
    // TODO: Заменить на CloudAdapter
    private final YandexDiskCloudAdapter mYandexDiskCloudAdapter;


    public UpdatesFetcher(AppPreferences appPreferences,
                          CloudItemRepository cloudItemRepository,
                          YandexDiskCloudAdapter yandexDiskCloudAdapter) {

        mAppPreferences = appPreferences;
        mCloudItemRepository = cloudItemRepository;
        mYandexDiskCloudAdapter = yandexDiskCloudAdapter;
    }


    /**
     * Получает новые фото из облака, сохраняет их в репозитории; возвращает список имён фотографий.
     * @return Список имён новых элементов.
     */
    public Single<List<String>> fetchNewPhotoWithNames() {
        return fetchNewPhoto()
                .flatMap(cloudItemList -> saveItemsInRepo(cloudItemList)
                .toSingle(() -> cloudItemList.stream()
                        .map(cloudItem -> cloudItem.name)
                        .collect(Collectors.toList())));
    }


    public Single<List<CloudItem>> fetchAllPhotos() {

        final String resourceKey = mAppPreferences.getResourceKey();

        if (TextUtils.isEmpty(resourceKey))
            return resourceKeyIsNullError();

        final YandexDiskRequestParams requestParams = new YandexDiskRequestParams(resourceKey);

        return mYandexDiskCloudAdapter.getList(requestParams, 0,
                        LimitsConfig.CHECK_FOR_UPDATES_LOADING_PORTION_SIZE,
                        mAppPreferences.getIsSortFromNewToOld())
                .flatMap(new Function<List<CloudItem>, SingleSource<List<CloudItem>>>() {
                    @Override
                    public SingleSource<List<CloudItem>> apply(List<CloudItem> cloudItemList) throws Exception {
                        return saveItemsInRepo(cloudItemList).toSingleDefault(cloudItemList);
                    }
                });
    }

    private Single<List<CloudItem>> fetchNewPhoto() {

        final String resourceKey = mAppPreferences.getResourceKey();
        final boolean isDirectSortOrder = mAppPreferences.getIsSortFromNewToOld();

        if (TextUtils.isEmpty(resourceKey))
            return resourceKeyIsNullError();

        return mCloudItemRepository.getExistingItemsCountSingle()
                .flatMap((Function<Integer, SingleSource<Integer>>) count -> {
                    if (0 == count)
                        return Single.error(new IllegalStateException("Нельзя проверять обновления, когда хранилище пусто."));
                    else
                        return Single.just(count);
                })
                .flatMap(new Function<Integer, SingleSource<List<CloudItem>>>() {
                    @Override
                    public SingleSource<List<CloudItem>> apply(Integer existingItemsCount) throws Exception {

                        YandexDiskRequestParams requestParams = new YandexDiskRequestParams(resourceKey);

                        final int offset = existingItemsCount + 1;

                        return mYandexDiskCloudAdapter.getList(requestParams,
                                offset,
                                LimitsConfig.CHECK_FOR_UPDATES_LOADING_PORTION_SIZE,
                                isDirectSortOrder);
                    }
                });
    }


    private Completable saveItemsInRepo(List<CloudItem> cloudItemList) {
        return mCloudItemRepository.addListCompletable(cloudItemList);
    }


    private Single<List<CloudItem>> resourceKeyIsNullError() {
        return Single.error(new IllegalArgumentException("Resource key is null"));
    }


    public Single<List<CloudItem>> fetchAllItemsAfterOffset(int offset) {

        final ListFetchResult<CloudItem> listFetchResult = new ListFetchResult<>();

        return getItemsRecursively(offset, listFetchResult)
                .flatMap(new Function<ListFetchResult<CloudItem>, SingleSource<List<CloudItem>>>() {
                    @Override
                    public SingleSource<List<CloudItem>> apply(ListFetchResult<CloudItem> fetchResult) throws Exception {
                        List<CloudItem> cloudItemList = fetchResult.getPayload();
                        mCloudItemRepository.addList(cloudItemList);
                        return Single.just(cloudItemList);
                    }
                });
    }

    private Single<ListFetchResult<CloudItem>> getItemsRecursively(final int offset,
                                                                   final ListFetchResult<CloudItem> intermediateFetchResult) {

        return getNewerItemsFromYandex(offset)
                .flatMap(new Function<List<CloudItem>, SingleSource<? extends ListFetchResult<CloudItem>>>() {
                    @Override
                    public SingleSource<? extends ListFetchResult<CloudItem>> apply(List<CloudItem> cloudItemList) throws Exception {

                        intermediateFetchResult.appendPayload(cloudItemList);

                        final int fetchedCount = cloudItemList.size();

                        if (0 == fetchedCount)
                            return Single.just(intermediateFetchResult);
                        else
                            return getItemsRecursively(offset+fetchedCount, intermediateFetchResult)
                                    .onErrorReturn(throwable -> {
                                        intermediateFetchResult.setError(throwable);
                                        return intermediateFetchResult;
                                    });
                    }
                });
    }

    private Single<List<CloudItem>> getNewerItemsFromYandex(int offset) {

        final String resourceKey = mAppPreferences.getResourceKey();

        if (TextUtils.isEmpty(resourceKey))
            return resourceKeyIsNullError();

        final YandexDiskRequestParams requestParams = new YandexDiskRequestParams(resourceKey);

        // Получение всегда идёт в прямом режиме (isDirectSortingOrder = true)
        return mYandexDiskCloudAdapter.getList(requestParams, offset,
                        LimitsConfig.CHECK_FOR_UPDATES_LOADING_PORTION_SIZE, true);
    }
}
