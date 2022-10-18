package com.github.aakumykov.yandex_disk_monitor.tools;

import android.text.TextUtils;

import androidx.annotation.Nullable;

import com.github.aakumykov.yandex_disk_monitor.cloud_adapters.yandex_disk.YandexDiskCloudAdapter;
import com.github.aakumykov.yandex_disk_monitor.cloud_adapters.yandex_disk.YandexDiskRequestParams;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.repository.cloud_item_repository.CloudItemRepository;

import java.util.List;
import java.util.stream.Collectors;

import io.reactivex.Completable;
import io.reactivex.Single;
import io.reactivex.SingleSource;
import io.reactivex.functions.Function;

/**
 * Получает новые ресурсы (сверх того числа, что содержатся в репозитории)
 * из облака и сохраняет их в репозитории.
 */
public class UpdatesFetcher {

    public static final String KEY_NEW_ITEMS_COUNT = "NEW_ITEMS_COUNT";

    @Nullable private final String mResourceKey;
    private final CloudItemRepository mCloudItemRepository;
    // TODO: Заменить на CloudAdapter
    private final YandexDiskCloudAdapter mYandexDiskCloudAdapter;


    public UpdatesFetcher(@Nullable String resourceKey,
                          CloudItemRepository cloudItemRepository,
                          YandexDiskCloudAdapter yandexDiskCloudAdapter) {

        mResourceKey = resourceKey;
        mCloudItemRepository = cloudItemRepository;
        mYandexDiskCloudAdapter = yandexDiskCloudAdapter;
    }


    /**
     * @return Список имён новых элементов.
     */
    public Single<List<String>> fetchNewPhotoWithNames() {
        return fetchNewPhoto()
                .flatMap(cloudItemList -> saveItemsInRepo(cloudItemList)
                .toSingle(() -> cloudItemList.stream()
                        .map(cloudItem -> cloudItem.name)
                        .collect(Collectors.toList())));
    }


    // FIXME: вынести resourceKey наружу
    // FIXME: что, если ошибки?
    private Single<List<CloudItem>> fetchNewPhoto() {

        if (TextUtils.isEmpty(mResourceKey))
            return Single.error(new IllegalArgumentException("Resource key is null"));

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

                        YandexDiskRequestParams requestParams =
                                new YandexDiskRequestParams(mResourceKey, null);

                        return mYandexDiskCloudAdapter.getListFromOffset(requestParams, existingItemsCount);
                    }
                });
    }


    private Completable saveItemsInRepo(List<CloudItem> cloudItemList) {
        return mCloudItemRepository.addListCompletable(cloudItemList);
    }
}
