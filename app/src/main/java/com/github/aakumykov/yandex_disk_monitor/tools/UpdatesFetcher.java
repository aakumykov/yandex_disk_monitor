package com.github.aakumykov.yandex_disk_monitor.tools;

import com.github.aakumykov.yandex_disk_monitor.cloud_adapters.yandex_disk.YandexDiskCloudAdapter;
import com.github.aakumykov.yandex_disk_monitor.cloud_adapters.yandex_disk.YandexDiskRequestParams;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;

import java.util.List;

import io.reactivex.Flowable;
import io.reactivex.Single;
import io.reactivex.SingleSource;
import io.reactivex.functions.Function;

public class UpdatesFetcher {

    public static final String KEY_NEW_ITEMS_COUNT = "NEW_ITEMS_COUNT";
    private final CloudItemRepository mCloudItemRepository;
    // TODO: Заменить на CloudAdapter
    private final YandexDiskCloudAdapter mYandexDiskCloudAdapter;

    public UpdatesFetcher(CloudItemRepository cloudItemRepository, YandexDiskCloudAdapter yandexDiskCloudAdapter) {
        mCloudItemRepository = cloudItemRepository;
        mYandexDiskCloudAdapter = yandexDiskCloudAdapter;
    }

    /**
     * @return Число новых элементов, полученных с сервера.
     */
    public Single<Integer> fetchNewPhotoWithCount() {
        return fetchNewPhoto().flatMap(new Function<List<CloudItem>, SingleSource<Integer>>() {
                            @Override
                            public SingleSource<Integer> apply(List<CloudItem> cloudItemList) throws Exception {
                                return mCloudItemRepository.addListCompletable(cloudItemList)
                                        .toSingleDefault(cloudItemList.size());
                            }
                        });
    }

    /**
     * @return Список имён новых элементов.
     */
    public Single<List<String>> fetchNewPhotoWithNames() {
        return fetchNewPhoto().flatMap(new Function<List<CloudItem>, SingleSource<? extends List<String>>>() {
            @Override
            public SingleSource<? extends List<String>> apply(List<CloudItem> cloudItems) throws Exception {
                return Flowable.fromIterable(cloudItems)
                        .map(cloudItem -> cloudItem.name)
                        .toList();
            }
        });
    }

    // FIXME: вынести resourceKey наружу
    // FIXME: что, если ошибки?
    private Single<List<CloudItem>> fetchNewPhoto() {

        final String resourceKey = "https://disk.yandex.ru/d/nYrrXKyv9cGUfQ";

        return mCloudItemRepository.getExistingItemsCountSingle()
                .flatMap(new Function<Integer, SingleSource<Integer>>() {
                    @Override
                    public SingleSource<Integer> apply(Integer count) throws Exception {
                        if (0 == count)
                            return Single.error(new IllegalStateException("Нельзя проверять обновления, когда хранилище пусто."));
                        else
                            return Single.just(count);
                    }
                })
                .flatMap(new Function<Integer, SingleSource<List<CloudItem>>>() {
                    @Override
                    public SingleSource<List<CloudItem>> apply(Integer existingItemsCount) throws Exception {

                        YandexDiskRequestParams requestParams = new YandexDiskRequestParams(
                                resourceKey, null);

                        return mYandexDiskCloudAdapter.getListFromOffset(requestParams, existingItemsCount);
                    }
                });
    }
}
