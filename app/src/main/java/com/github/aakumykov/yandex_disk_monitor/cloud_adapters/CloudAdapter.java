package com.github.aakumykov.yandex_disk_monitor.cloud_adapters;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;

import java.util.List;

import io.reactivex.Single;

public interface CloudAdapter<SourceObjectType> {

    // TODO: Сделать CloudItem интерфейсом

    <T> Single<List<CloudItem>> getList(T requestParams, int offset, int limit, boolean isDirectSortOrder);

    <T> Single<String> getDownloadLink(T requestParams);


    CloudItem object2cloudItem(@NonNull SourceObjectType resource);

    @NonNull String hashFromNameAndCreationTime(@NonNull SourceObjectType resource);
}
