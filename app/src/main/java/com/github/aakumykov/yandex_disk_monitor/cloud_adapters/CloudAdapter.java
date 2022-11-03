package com.github.aakumykov.yandex_disk_monitor.cloud_adapters;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.enums.SortingMode;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

import java.util.List;

import io.reactivex.Single;

public interface CloudAdapter<SourceObjectType> {

    // TODO: Сделать CloudItem интерфейсом

    <T> Single<List<CloudItem>> getList(T requestParams);

    <T> Single<List<CloudItem>> getListSortedByTimeWithLimit(T requestParams,
                                                             SortingMode sortingMode,
                                                             CloudItem offsetItem,
                                                             int limit);

    <T> Single<List<CloudItem>> getListWithOffsetAndLimit(T requestParams, int offset, int limit);

    <T> Single<String> getDownloadLink(T requestParams);


    CloudItem object2cloudItem(@NonNull SourceObjectType resource);

    @NonNull String fileNameForResource(@NonNull SourceObjectType resource);

    @NonNull String sortingMode2stringField(@NonNull SortingMode sortingMode);

    @NonNull String cloudItem2offsetString(@NonNull SortingMode sortingMode, @NonNull CloudItem cloudItem);
}
