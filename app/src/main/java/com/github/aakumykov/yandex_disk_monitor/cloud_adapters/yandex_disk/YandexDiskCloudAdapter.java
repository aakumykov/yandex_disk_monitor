package com.github.aakumykov.yandex_disk_monitor.cloud_adapters.yandex_disk;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.cloud_adapters.CloudAdapter;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.github.aakumykov.yandex_disk_monitor.utils.MD5;
import com.github.aakumykov.yandex_disk_monitor.yandex_disk_adapter.YandexDiskAdapter;
import com.yandex.disk.rest.json.Resource;

import java.util.List;

import io.reactivex.Flowable;
import io.reactivex.Single;

public class YandexDiskCloudAdapter implements CloudAdapter<Resource> {

    private final YandexDiskAdapter mYandexDiskAdapter;

    public YandexDiskCloudAdapter(YandexDiskAdapter yandexDiskAdapter) {
        mYandexDiskAdapter = yandexDiskAdapter;
    }


    @Override
    public <RequestParams> Single<List<CloudItem>> getList(RequestParams requestParams) {

        YandexDiskGetListRequestParams params = (YandexDiskGetListRequestParams) requestParams;

        return mYandexDiskAdapter.listRemoteDir(params.resourceKey, params.pathInsideResource)
                .flatMap(resources -> Flowable.fromIterable(resources)
                        .map(this::resource2cloudItem)
                        .toList());
    }

    @Override
    public <T> Single<List<CloudItem>> getListNewerThatTime(T requestParams, long fromTime) {
        throw new RuntimeException("Не реализовано");
    }

    @Override
    public CloudItem resource2cloudItem(@NonNull Resource resource) {
        return new CloudItem(
                resource.getName(),
                resource.isDir(),
                resource.getPublicKey(),
                resource.getPath().getPath(),
                resource.getPreview(),
                resource.getCreated().getTime(),
                resource.getModified().getTime(),
                fileNameForResource(resource)
        );
    }

    @NonNull @Override
    public String fileNameForResource(@NonNull Resource resource) {
        return MD5.hash(resource.getName() + resource.getModified());
    }
}
